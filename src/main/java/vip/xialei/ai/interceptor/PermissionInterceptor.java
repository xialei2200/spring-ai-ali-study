package vip.xialei.ai.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import vip.xialei.ai.annotation.RequireRoles;
import vip.xialei.ai.model.dto.Result;
import vip.xialei.ai.exception.ErrorCode;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 权限校验拦截器
 * 检查用户是否有权访问带@RequireRoles注解的方法
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequireRoles requireRoles = handlerMethod.getMethodAnnotation(RequireRoles.class);

        // 没有@RequireRoles注解，直接放行
        if (requireRoles == null) {
            return true;
        }

        // 获取请求中的用户角色
        @SuppressWarnings("unchecked")
        List<String> userRoles = (List<String>) request.getAttribute("roles");

        if (userRoles == null || userRoles.isEmpty()) {
            // 用户未登录或无角色
            sendForbidden(response, ErrorCode.UNAUTHORIZED.getMessage());
            return false;
        }

        // 获取需要的角色
        String[] requiredRoles = requireRoles.value();
        boolean requireAll = requireRoles.requireAll();

        boolean hasPermission;

        if (requireAll) {
            // 需要全部角色
            hasPermission = userRoles.containsAll(Arrays.asList(requiredRoles));
        } else {
            // 需要任意一个角色
            Set<String> requiredSet = new HashSet<>(Arrays.asList(requiredRoles));
            hasPermission = userRoles.stream().anyMatch(requiredSet::contains);
        }

        if (!hasPermission) {
            sendForbidden(response, ErrorCode.FORBIDDEN.getMessage());
            return false;
        }

        return true;
    }

    private void sendForbidden(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":\"4003\",\"message\":\"" + message + "\",\"data\":null}");
    }
}
