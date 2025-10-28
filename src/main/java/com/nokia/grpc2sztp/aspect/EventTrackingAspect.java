package com.nokia.grpc2sztp.aspect;

import com.nokia.grpc2sztp.service.EventService;
import com.nokia.grpc2sztp.util.UserContextHelper;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Method;

/**
 * AOP Aspect for Automatic Event Tracking
 * 
 * This aspect automatically intercepts all REST API endpoint calls
 * and records them as events in the event_table.
 * 
 * It captures:
 * - Which endpoint was called (event name)
 * - Who called it (triggered by)
 * - The result (success or failure)
 * - Any system impact (based on the operation)
 */
@Aspect
@Component
public class EventTrackingAspect {
    
    private static final Logger logger = LoggerFactory.getLogger(EventTrackingAspect.class);
    
    private final EventService eventService;
    
    @Autowired
    public EventTrackingAspect(EventService eventService) {
        this.eventService = eventService;
    }
    
    /**
     * Pointcut that matches all REST controller methods
     * Matches any method in a class annotated with @RestController
     * and the method itself is annotated with a request mapping annotation
     */
    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *) && " +
              "(@annotation(org.springframework.web.bind.annotation.GetMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.DeleteMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.RequestMapping))")
    public void restControllerMethods() {}
    
    /**
     * Around advice that wraps REST controller method execution
     * Records the API call as an event before and after execution
     */
    @Around("restControllerMethods()")
    public Object trackRestApiCall(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        String httpMethod = getHttpMethod(joinPoint);
        String endpoint = getEndpoint(joinPoint);
        String triggeredBy = getUserIdentifier();
        
        String eventName = String.format("%s %s", httpMethod, endpoint);
        
        logger.debug("Tracking API call: {}", eventName);
        
        Object result = null;
        String resultStatus = "UNKNOWN";
        String systemImpact = "";
        
        try {
            // Execute the actual method
            result = joinPoint.proceed();
            
            resultStatus = "SUCCESS";
            systemImpact = String.format("API endpoint %s executed successfully", methodName);
            
        } catch (Exception e) {
            resultStatus = "FAILURE";
            systemImpact = String.format("API endpoint %s failed with error: %s", 
                                        methodName, e.getMessage());
            logger.error("API call failed: {}", eventName, e);
            
            // Record the failure event before re-throwing
            try {
                eventService.recordEvent(eventName, triggeredBy, resultStatus, systemImpact);
            } catch (Exception recordingException) {
                logger.error("Failed to record event for failed API call: {}", eventName, recordingException);
            }
            
            throw e; // Re-throw to maintain normal error handling
        }
        
        // Record successful event
        try {
            eventService.recordEvent(eventName, triggeredBy, resultStatus, systemImpact);
        } catch (Exception e) {
            // Don't let event recording failure affect the actual API call
            logger.error("Failed to record event for API call: {}", eventName, e);
        }
        
        return result;
    }
    
    /**
     * Extract HTTP method from the annotation
     */
    private String getHttpMethod(JoinPoint joinPoint) {
        try {
            Method method = ((org.aspectj.lang.reflect.MethodSignature) joinPoint.getSignature()).getMethod();
            
            if (method.isAnnotationPresent(GetMapping.class)) {
                return "GET";
            } else if (method.isAnnotationPresent(PostMapping.class)) {
                return "POST";
            } else if (method.isAnnotationPresent(PutMapping.class)) {
                return "PUT";
            } else if (method.isAnnotationPresent(DeleteMapping.class)) {
                return "DELETE";
            } else if (method.isAnnotationPresent(RequestMapping.class)) {
                RequestMapping mapping = method.getAnnotation(RequestMapping.class);
                if (mapping.method().length > 0) {
                    return mapping.method()[0].name();
                }
            }
        } catch (Exception e) {
            logger.warn("Could not determine HTTP method", e);
        }
        return "UNKNOWN";
    }
    
    /**
     * Extract endpoint path from the annotations
     */
    private String getEndpoint(JoinPoint joinPoint) {
        try {
            Method method = ((org.aspectj.lang.reflect.MethodSignature) joinPoint.getSignature()).getMethod();
            Class<?> controllerClass = joinPoint.getTarget().getClass();
            
            // Get base path from controller
            String basePath = "";
            if (controllerClass.isAnnotationPresent(RequestMapping.class)) {
                RequestMapping classMapping = controllerClass.getAnnotation(RequestMapping.class);
                if (classMapping.value().length > 0) {
                    basePath = classMapping.value()[0];
                } else if (classMapping.path().length > 0) {
                    basePath = classMapping.path()[0];
                }
            }
            
            // Get method path
            String methodPath = "";
            if (method.isAnnotationPresent(GetMapping.class)) {
                GetMapping mapping = method.getAnnotation(GetMapping.class);
                methodPath = mapping.value().length > 0 ? mapping.value()[0] : "";
            } else if (method.isAnnotationPresent(PostMapping.class)) {
                PostMapping mapping = method.getAnnotation(PostMapping.class);
                methodPath = mapping.value().length > 0 ? mapping.value()[0] : "";
            } else if (method.isAnnotationPresent(PutMapping.class)) {
                PutMapping mapping = method.getAnnotation(PutMapping.class);
                methodPath = mapping.value().length > 0 ? mapping.value()[0] : "";
            } else if (method.isAnnotationPresent(DeleteMapping.class)) {
                DeleteMapping mapping = method.getAnnotation(DeleteMapping.class);
                methodPath = mapping.value().length > 0 ? mapping.value()[0] : "";
            } else if (method.isAnnotationPresent(RequestMapping.class)) {
                RequestMapping mapping = method.getAnnotation(RequestMapping.class);
                if (mapping.value().length > 0) {
                    methodPath = mapping.value()[0];
                } else if (mapping.path().length > 0) {
                    methodPath = mapping.path()[0];
                }
            }
            
            return basePath + methodPath;
            
        } catch (Exception e) {
            logger.warn("Could not determine endpoint path", e);
            return joinPoint.getSignature().getName();
        }
    }
    
    /**
     * Get the user identifier from the current request context
     * In a real application, this would extract from JWT token, session, etc.
     * 
     * For gRPC context, you could use UserContextHelper.getCurrentAuthToken() and decode the JWT
     * For REST context with Spring Security, use: SecurityContextHolder.getContext().getAuthentication().getName()
     */
    private String getUserIdentifier() {
        // In production, you would extract this from:
        // 1. Spring Security context: SecurityContextHolder.getContext().getAuthentication().getName()
        // 2. JWT token: decode the token from Authorization header
        // 3. gRPC context: UserContextHelper.getCurrentAuthToken() and decode
        
        // For now, return a default value
        // This allows the feature to work immediately while you can customize user extraction later
        return "api-user";
    }
}
