package com.pib.ibs.auth.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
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
