package com.campus.secondhand.interceptor;

import com.campus.secondhand.annotation.RequireRole;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.util.JwtUtil;
import com.campus.secondhand.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {
    private final JwtUtil jwtUtil;

    private static final List<String> WHITE_LIST = List.of(
            "/api/user/register",
            "/api/user/login",
            "/api/product/list",
            "/api/product/detail"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String uri = request.getRequestURI();
        if (isWhite(uri)) {
            return true;
        }
        String token = resolveToken(request);
        if (token == null || token.isBlank()) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        try {
            Long userId = jwtUtil.parseUserId(token);
            String role = jwtUtil.parseRole(token);
            UserContext.set(userId, role);
        } catch (Exception e) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        checkRole(handler);
        return true;
    }

    private boolean isWhite(String uri) {
        for (String p : WHITE_LIST) {
            if (uri.equals(p) || uri.startsWith(p + "/")) {
                return true;
            }
        }
        return false;
    }

    private void checkRole(Object handler) {
        if (!(handler instanceof HandlerMethod method)) {
            return;
        }
        RequireRole require = method.getMethodAnnotation(RequireRole.class);
        if (require == null) {
            require = method.getBeanType().getAnnotation(RequireRole.class);
        }
        if (require != null && !require.value().equals(UserContext.getRole())) {
            throw new BusinessException(403, "无权限执行该操作");
        }
    }

    private String resolveToken(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7);
        }
        return request.getHeader("token");
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}
