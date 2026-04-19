package com.zixishi.server.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zixishi.server.annotation.OperationLog;
import com.zixishi.server.context.UserContext;
import com.zixishi.server.entity.Admin;
import com.zixishi.server.entity.OperationLog;
import com.zixishi.server.service.AdminService;
import com.zixishi.server.service.OperationLogService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;

@Aspect
@Component
public class OperationLogAspect {

    private static final Logger logger = LoggerFactory.getLogger(OperationLogAspect.class);

    @Resource
    private OperationLogService operationLogService;

    @Resource
    private AdminService adminService;

    @Resource
    private ObjectMapper objectMapper;

    @Around("@annotation(com.zixishi.server.annotation.OperationLog)")
    public Object logOperation(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperationLog operationLogAnnotation = method.getAnnotation(OperationLog.class);
        
        OperationLog operationLog = new OperationLog();
        operationLog.setOperationModule(operationLogAnnotation.module());
        operationLog.setOperationType(operationLogAnnotation.type());
        operationLog.setOperationDescription(operationLogAnnotation.description());
        
        Long adminId = UserContext.getUserId();
        String userType = UserContext.getUserType();
        
        if (adminId != null && "ADMIN".equals(userType)) {
            operationLog.setAdminId(adminId);
            Admin admin = adminService.getById(adminId);
            if (admin != null) {
                operationLog.setAdminUsername(admin.getUsername());
                operationLog.setAdminName(admin.getName());
            }
        }
        
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            operationLog.setRequestMethod(request.getMethod());
            operationLog.setRequestUrl(request.getRequestURI());
            operationLog.setIpAddress(getClientIp(request));
            operationLog.setUserAgent(request.getHeader("User-Agent"));
        }
        
        try {
            Object[] args = joinPoint.getArgs();
            if (args != null && args.length > 0) {
                StringBuilder paramsBuilder = new StringBuilder();
                for (int i = 0; i < args.length; i++) {
                    if (args[i] != null && !isSensitiveObject(args[i])) {
                        try {
                            paramsBuilder.append("param").append(i).append(": ")
                                    .append(objectMapper.writeValueAsString(args[i])).append("; ");
                        } catch (Exception e) {
                            paramsBuilder.append("param").append(i).append(": ")
                                    .append(args[i].toString()).append("; ");
                        }
                    }
                }
                String params = paramsBuilder.toString();
                if (params.length() > 2000) {
                    params = params.substring(0, 2000) + "...";
                }
                operationLog.setRequestParams(params);
            }
        } catch (Exception e) {
            logger.warn("Failed to serialize request params: {}", e.getMessage());
        }
        
        Object result = null;
        try {
            result = joinPoint.proceed();
            operationLog.setStatus(1);
        } catch (Throwable throwable) {
            operationLog.setStatus(0);
            String errorMsg = throwable.getMessage();
            if (errorMsg != null && errorMsg.length() > 500) {
                errorMsg = errorMsg.substring(0, 500) + "...";
            }
            operationLog.setErrorMessage(errorMsg);
            throw throwable;
        } finally {
            long executeTime = System.currentTimeMillis() - startTime;
            operationLog.setExecuteTime(executeTime);
            operationLog.setCreateTime(LocalDateTime.now());
            
            try {
                operationLogService.save(operationLog);
            } catch (Exception e) {
                logger.error("Failed to save operation log: {}", e.getMessage(), e);
            }
        }
        
        return result;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private boolean isSensitiveObject(Object obj) {
        if (obj == null) {
            return false;
        }
        String className = obj.getClass().getName().toLowerCase();
        return className.contains("password") 
                || className.contains("token")
                || className.contains("secret");
    }
}
