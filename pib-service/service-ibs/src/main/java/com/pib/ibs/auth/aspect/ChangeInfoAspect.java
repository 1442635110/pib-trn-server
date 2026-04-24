package com.pib.ibs.auth.aspect;

import com.pib.ibs.auth.controller.IbsAuthController;
import java.lang.System.Logger;
import java.lang.reflect.Method;

import org.apache.ibatis.binding.MapperMethod.MethodSignature;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.checkerframework.common.value.qual.StaticallyExecutable;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ChangeInfoAspect {
	
	
	// 切点
	@Pointcut("execution(* com.pib.ibs.auth.controller.IbsAuthLoginController.changePwd(..))")
	public void changeInfoPointCut() {};
	
	@Before("changeInfoPointCut()")
	public void beforAspect(JoinPoint joinPoint) {
		String methodName = joinPoint.getSignature().getName();
		System.out.println("有请求进入方法：" + methodName);
		
	}

}
