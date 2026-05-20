package com.techtalk.config;

import com.techtalk.annotation.CurrentUser;
import com.techtalk.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Slf4j
@Component
@RequiredArgsConstructor
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    private final JwtUtils jwtUtils;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUser.class)
                && parameter.getParameterType().equals(Long.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter,
                                  ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest,
                                  WebDataBinderFactory binderFactory) {
        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        if (request == null) {
            log.warn("CurrentUser: request is null");
            return null;
        }

        String authHeader = request.getHeader("Authorization");
        String url = request.getRequestURI();
        log.info("CurrentUser: URI={}, Authorization header={}", url,
                authHeader != null ? authHeader.substring(0, Math.min(20, authHeader.length())) + "..." : "NULL");

        String token = authHeader;
        if (token == null) {
            token = request.getParameter("token");
            if (token != null) {
                token = "Bearer " + token;
                log.info("CurrentUser: got token from URL param");
            }
        }
        if (token == null) {
            log.warn("CurrentUser: no token found in request");
            return null;
        }
        if (!token.startsWith("Bearer ")) {
            log.warn("CurrentUser: token does not start with 'Bearer '");
            return null;
        }

        token = token.substring(7);
        if (!jwtUtils.validateToken(token)) {
            log.warn("CurrentUser: token validation failed");
            return null;
        }

        Long userId = jwtUtils.getUserIdFromToken(token);
        log.info("CurrentUser: resolved userId={}", userId);
        return userId;
    }
}
