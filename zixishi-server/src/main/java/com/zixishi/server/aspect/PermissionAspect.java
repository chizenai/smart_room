package com.zixishi.server.aspect;

import com.zixishi.server.annotation.RequiresPermission;
import com.zixishi.server.common.R;
import com.zixishi.server.context.UserContext;
import com.zixishi.server.service.PermissionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.lang.reflect.Method;

@Aspect
@Component
public class PermissionAspect {

    private static final Logger logger = LoggerFactory.getLogger(PermissionAspect.class);

    @Resource
    private PermissionService permissionService;

    @Resource
    private ObjectMapper objectMapper;

    @Around("@annotation(com.zixishi.server.annotation.RequiresPermission) || @within(com.zixishi.server.annotation.RequiresPermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        RequiresPermission methodPermission = method.getAnnotation(RequiresPermission.class);
        RequiresPermission classPermission = method.getDeclaringClass().getAnnotation(RequiresPermission.class);
        
        String requiredPermission = null;
        if (methodPermission != null) {
            requiredPermission = methodPermission.value();
        } else if (classPermission != null) {
            requiredPermission = classPermission.value();
        }
        
        if (requiredPermission == null || requiredPermission.isEmpty()) {
            return joinPoint.proceed();
        }
        
        Long adminId = UserContext.getUserId();
        String userType = UserContext.getUserType();
        
        if (adminId == null || !"ADMIN".equals(userType)) {
            logger.warn("Permission denied: No valid admin context");
            return sendForbiddenResponse("您没有访问权限，请登录");
        }
        
        boolean hasPermission = permissionService.hasPermission(adminId, requiredPermission);
        if (!hasPermission) {
            logger.warn("Permission denied: Admin {} does not have permission {}", adminId, requiredPermission);
            return sendForbiddenResponse("您没有执行此操作的权限");
        }
        
        return joinPoint.proceed();
    }

    private Object sendForbiddenResponse(String message) throws IOException {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletResponse response = attributes.getResponse();
            if (response != null) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");
                R<Void> result = R.error(403, message);
                response.getWriter().write(objectMapper.writeValueAsString(result));
                response.getWriter().flush();
                return null;
            }
        }
        throw new RuntimeException(message);
    }
}
