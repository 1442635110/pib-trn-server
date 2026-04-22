package com.pib.common.datasource.acpect;

import com.pib.common.datasource.annotation.DynamicDS;
import com.pib.common.datasource.holder.SmsDataSourceContextHolder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.lang.reflect.Method;

@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SmsDataSourceAspect {

	private static Logger log = LoggerFactory.getLogger(SmsDataSourceAspect.class);
	
    /**
     * 动态数据源切换切面
     * 拦截标注了 @DynamicDS 注解的方法，根据注解值切换数据源
     *
     * @param joinPoint 切点对象，包含方法执行的相关信息
     * @return 目标方法的执行结果
     * @throws Throwable 方法执行过程中可能抛出的异常
     */
    @Around("@within(com.pib.common.datasource.annotation.DynamicDS) || @annotation(com.pib.common.datasource.annotation.DynamicDS)")
    public Object switchDataSource(ProceedingJoinPoint joinPoint) throws Throwable{
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        //优先使用方法上的注解
        DynamicDS dynamicDS = method.getAnnotation(DynamicDS.class);
        // 如果方法上没有注解，则获取类上的注解
        if (dynamicDS == null) {
            dynamicDS = joinPoint.getTarget().getClass().getAnnotation(DynamicDS.class);
        }
        String dataSourceKey = dynamicDS.value();
        if (log.isDebugEnabled()){
            log.debug("set datasource is {}", dataSourceKey);
        }
        SmsDataSourceContextHolder.push(dataSourceKey);
        try {
            return joinPoint.proceed();
        }finally {
            SmsDataSourceContextHolder.poll();
            if (log.isDebugEnabled()){
                log.info("{}: clean datasource success", Thread.currentThread().getName());
            }
        }
    }
}
