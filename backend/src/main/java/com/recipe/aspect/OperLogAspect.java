package com.recipe.aspect;

import cn.hutool.json.JSONUtil;
import com.recipe.annotation.OperLog;
import com.recipe.entity.OperationLog;
import com.recipe.mapper.OperationLogMapper;
import com.recipe.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    private final OperationLogMapper operationLogMapper;

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint point, OperLog operLog) throws Throwable {
        Object result = point.proceed();
        
        try {
            OperationLog logEntity = new OperationLog();
            logEntity.setUserId(UserContext.getUserId());
            logEntity.setUsername(UserContext.getUsername());
            logEntity.setModule(operLog.module());
            logEntity.setAction(operLog.action());
            logEntity.setParams(JSONUtil.toJsonStr(point.getArgs()));
            
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                logEntity.setIp(getClientIp(request));
            }
            
            operationLogMapper.insert(logEntity);
        } catch (Exception e) {
            log.error("记录操作日志失败", e);
        }
        
        return result;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
