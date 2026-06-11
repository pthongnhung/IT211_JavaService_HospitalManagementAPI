package com.hospital.api.aop;

import com.hospital.api.model.dto.response.AppointmentResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class AuditLogAspect {
    private static final Logger log = LoggerFactory.getLogger(AuditLogAspect.class);

    /**
     * FR-11 / AF1: log execution time for all controller and service functions.
     * Logging is separated from business code by AOP as required by SRS.
     */
    @Around("execution(* com.hospital.api.controller..*(..)) || execution(* com.hospital.api.service..*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - start;
            log.info("[PERFORMANCE] {} executed in {} ms{}",
                    joinPoint.getSignature().toShortString(), duration, currentRequestInfo());
            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - start;
            log.error("[PERFORMANCE-ERROR] {} failed in {} ms{} - {}",
                    joinPoint.getSignature().toShortString(), duration, currentRequestInfo(), ex.getMessage());
            throw ex;
        }
    }

    @AfterReturning(pointcut = "execution(* com.hospital.api.service.AppointmentService.createAppointment(..))", returning = "result")
    public void logAppointmentCreated(JoinPoint joinPoint, Object result) {
        if (result instanceof AppointmentResponse response) {
            log.info("[AUDIT] Patient ID: {} created Appointment ID: {} with Doctor ID: {} at {}",
                    response.getPatientId(), response.getId(), response.getDoctorId(), response.getTimeSlot());
        }
    }

    @AfterThrowing(pointcut = "execution(* com.hospital.api.service..*(..))", throwing = "ex")
    public void logServiceException(JoinPoint joinPoint, Throwable ex) {
        log.error("[AUDIT-ERROR] Method {} failed: {}", joinPoint.getSignature().toShortString(), ex.getMessage());
    }

    private String currentRequestInfo() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) return "";
        HttpServletRequest request = attrs.getRequest();
        return " [" + request.getMethod() + " " + request.getRequestURI() + "]";
    }
}
