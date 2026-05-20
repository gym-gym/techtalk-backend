package com.techtalk.aspect;

import com.techtalk.annotation.OperationLog;
import com.techtalk.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final JwtUtils jwtUtils;

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long start = System.currentTimeMillis();

        // 获取当前用户
        String username = getCurrentUsername();

        // 执行方法
        Object result = joinPoint.proceed();

        long cost = System.currentTimeMillis() - start;

        log.info("[操作日志] 用户:{} | 操作:{} | 耗时:{}ms",
                username != null ? username : "anonymous",
                operationLog.value(),
                cost);

        return result;
    }

    private String getCurrentUsername() {
        return Optional.ofNullable(RequestContextHolder.getRequestAttributes())
                .filter(ServletRequestAttributes.class::isInstance)
                .map(ServletRequestAttributes.class::cast)
                .map(ServletRequestAttributes::getRequest)
                .map(req -> req.getHeader("Authorization"))
                .filter(token -> token.startsWith("Bearer "))
                .map(token -> token.substring(7))
                .filter(jwtUtils::validateToken)
                .map(jwtUtils::getUsernameFromToken)
                .orElse(null);
    }
}
