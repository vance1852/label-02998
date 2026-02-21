package com.recipe.interceptor;

import com.recipe.common.BusinessException;
import com.recipe.util.JwtUtil;
import com.recipe.util.UserContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        
        String token = request.getHeader("Authorization");
        
        // 允许 GET /api/recipe/{数字id} 无需认证（但如有token仍解析）
        String uri = request.getRequestURI();
        if ("GET".equalsIgnoreCase(request.getMethod()) && uri.matches("/api/recipe/\\d+")) {
            if (StringUtils.hasText(token)) {
                trySetContext(token);
            }
            return true;
        }
        
        if (!StringUtils.hasText(token)) {
            throw new BusinessException(401, "请先登录");
        }
        
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        if (!jwtUtil.validateToken(token)) {
            throw new BusinessException(401, "登录已过期，请重新登录");
        }
        
        Claims claims = jwtUtil.parseToken(token);
        UserContext.setUserId(Long.parseLong(claims.getSubject()));
        UserContext.setUsername(claims.get("username", String.class));
        UserContext.setRole(claims.get("role", Integer.class));
        
        return true;
    }
    
    private void trySetContext(String token) {
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            if (jwtUtil.validateToken(token)) {
                Claims claims = jwtUtil.parseToken(token);
                UserContext.setUserId(Long.parseLong(claims.getSubject()));
                UserContext.setUsername(claims.get("username", String.class));
                UserContext.setRole(claims.get("role", Integer.class));
            }
        } catch (Exception ignored) {}
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}
