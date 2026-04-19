package vip.xialei.ai.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import vip.xialei.ai.interceptor.JwtInterceptor;
import vip.xialei.ai.interceptor.PermissionInterceptor;
import vip.xialei.ai.interceptor.TraceIdInterceptor;

/**
 * Web MVC配置
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;
    private final PermissionInterceptor permissionInterceptor;
    private final TraceIdInterceptor traceIdInterceptor;

    public WebMvcConfig(JwtInterceptor jwtInterceptor,
                        PermissionInterceptor permissionInterceptor,
                        TraceIdInterceptor traceIdInterceptor) {
        this.jwtInterceptor = jwtInterceptor;
        this.permissionInterceptor = permissionInterceptor;
        this.traceIdInterceptor = traceIdInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // TraceId拦截器最先执行，设置traceId
        registry.addInterceptor(traceIdInterceptor)
                .addPathPatterns("/**");

        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**");

        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/**");
    }
}
