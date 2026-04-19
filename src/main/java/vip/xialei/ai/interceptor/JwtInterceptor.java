package vip.xialei.ai.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import vip.xialei.ai.config.JwtConfig;
import vip.xialei.ai.model.dto.JwtUser;
import vip.xialei.ai.util.JwtUtil;

import java.io.IOException;

/**
 * JWT解析拦截器
 * 解析Token并设置用户信息到请求属性中
 */
@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtConfig jwtConfig;

    public JwtInterceptor(JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行OPTIONS请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 获取Authorization header（不区分大小写）
        String token = null;
        String headerName = jwtConfig.getHeaderName();
        java.util.Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String name = headerNames.nextElement();
            if (name.equalsIgnoreCase(headerName)) {
                token = request.getHeader(name);
                break;
            }
        }

        if (token == null || token.isEmpty()) {
            // 无Token，放行（部分接口可能不需要认证）
            return true;
        }

        String pureToken = null;
        try {
            // 移除前缀
            pureToken = JwtUtil.removePrefix(token, jwtConfig);

            // 验证Token
            if (JwtUtil.validateToken(pureToken, jwtConfig)) {
                // 解析用户信息
                JwtUser user = JwtUtil.getUserFromToken(pureToken, jwtConfig);

                // 设置到请求属性中，供后续使用
                request.setAttribute("userId", user.getId());
                request.setAttribute("phone", user.getPhone());
                request.setAttribute("roles", user.getRoles());
                log.info("JWT解析成功: userId={}, phone={}, roles={}", user.getId(), user.getPhone(), user.getRoles());
            } else {
                log.warn("JWT Token无效, token={}", pureToken);
            }
        } catch (Exception e) {
            log.error("JWT解析异常: {}, token={}", e.getMessage(), pureToken, e);
            // Token解析失败，不阻断请求（由PermissionInterceptor处理权限校验）
        }

        return true;
    }
}
