package com.banksphere.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Around("execution(* com.banksphere.service.*.*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();

        log.info("Début de la méthode : {}", methodName);

        Object result = joinPoint.proceed();

        long duration = System.currentTimeMillis() - start;
        log.info("Fin de la méthode : {} - Durée : {} ms", methodName, duration);

        return result;
    }
}