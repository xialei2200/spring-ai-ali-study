package vip.xialei.ai.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.method.HandlerMethod;
import vip.xialei.ai.annotation.RequireRoles;

import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * PermissionInterceptor单元测试
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PermissionInterceptorTest {

    private PermissionInterceptor permissionInterceptor;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @BeforeEach
    void setUp() {
        permissionInterceptor = new PermissionInterceptor();
    }

    @Test
    void testPreHandle_NoAnnotation() throws Exception {
        HandlerMethod handlerMethod = mock(HandlerMethod.class);
        when(handlerMethod.getMethod()).thenReturn(Object.class.getMethod("toString"));

        boolean result = permissionInterceptor.preHandle(request, response, handlerMethod);

        assertTrue(result);
    }

    @Test
    void testPreHandle_HasRequiredRole() throws Exception {
        Method method = TestController.class.getMethod("adminOnly");
        HandlerMethod handlerMethod = mock(HandlerMethod.class);
        when(handlerMethod.getMethod()).thenReturn(method);
        when(request.getAttribute("roles")).thenReturn(Arrays.asList("admin"));

        boolean result = permissionInterceptor.preHandle(request, response, handlerMethod);

        assertTrue(result);
    }

    @Test
    void testPreHandle_HasOneOfRequiredRoles() throws Exception {
        Method method = TestController.class.getMethod("adminOrEditor");
        HandlerMethod handlerMethod = mock(HandlerMethod.class);
        when(handlerMethod.getMethod()).thenReturn(method);
        when(request.getAttribute("roles")).thenReturn(Arrays.asList("editor"));

        boolean result = permissionInterceptor.preHandle(request, response, handlerMethod);

        assertTrue(result);
    }

    @Test
    void testPreHandle_NoRoles() throws Exception {
        Method method = TestController.class.getMethod("adminOnly");
        HandlerMethod handlerMethod = mock(HandlerMethod.class);
        when(handlerMethod.getMethod()).thenReturn(method);
        when(request.getAttribute("roles")).thenReturn(null);

        boolean result = permissionInterceptor.preHandle(request, response, handlerMethod);

        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
    }

    @Test
    void testPreHandle_InsufficientRole() throws Exception {
        Method method = TestController.class.getMethod("adminOnly");
        HandlerMethod handlerMethod = mock(HandlerMethod.class);
        when(handlerMethod.getMethod()).thenReturn(method);
        when(request.getAttribute("roles")).thenReturn(Arrays.asList("user"));

        boolean result = permissionInterceptor.preHandle(request, response, handlerMethod);

        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
    }

    @Test
    void testPreHandle_RequireAll_HasAll() throws Exception {
        Method method = TestController.class.getMethod("adminAndEditor");
        HandlerMethod handlerMethod = mock(HandlerMethod.class);
        when(handlerMethod.getMethod()).thenReturn(method);
        when(request.getAttribute("roles")).thenReturn(Arrays.asList("admin", "editor", "user"));

        boolean result = permissionInterceptor.preHandle(request, response, handlerMethod);

        assertTrue(result);
    }

    @Test
    void testPreHandle_RequireAll_MissingOne() throws Exception {
        Method method = TestController.class.getMethod("adminAndEditor");
        HandlerMethod handlerMethod = mock(HandlerMethod.class);
        when(handlerMethod.getMethod()).thenReturn(method);
        when(request.getAttribute("roles")).thenReturn(Arrays.asList("admin"));

        boolean result = permissionInterceptor.preHandle(request, response, handlerMethod);

        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
    }

    // 测试用Controller
    static class TestController {
        @RequireRoles("admin")
        public void adminOnly() {}

        @RequireRoles({"admin", "editor"})
        public void adminOrEditor() {}

        @RequireRoles(value = {"admin", "editor"}, requireAll = true)
        public void adminAndEditor() {}
    }
}
