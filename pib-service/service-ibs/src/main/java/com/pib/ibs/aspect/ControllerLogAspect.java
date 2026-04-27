package com.pib.ibs.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ControllerLogAspect {

    private static final Logger log = LoggerFactory.getLogger(ControllerLogAspect.class);

    @Pointcut("execution(* com.pib.ibs.*.controller..*.*(..))")
    public void controllerLogPointcut() {
    }

    @Before("controllerLogPointcut()")
    public void logControllerMethodInfo(JoinPoint joinPoint) {
        // 1. 获取方法签名（类名+方法名）
        String methodFullName = joinPoint.getSignature().toShortString();
        // 2. 获取方法入参
        Object[] args = joinPoint.getArgs();

        // 3. 打印到控制台
        log.info("【Controller 方法调用】方法名：{}", methodFullName);
        log.info("【Controller 方法调用】入参：{}", args);
    }
}