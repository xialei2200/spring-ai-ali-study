package vip.xialei.ai.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

/**
 * TraceId 拦截器
 * 从 HTTP Header 中获取 X-TraceId，如果不存在则自动生成
 * 生成格式: yyyyMMddHHmmssSSS + 5位随机数
 */
@Component
public class TraceIdInterceptor implements HandlerInterceptor {

    private static final String TRACE_ID_HEADER = "X-TraceId";
    private static final String TRACE_ID_KEY = "traceId";
    private static final Random RANDOM = new Random();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String traceId = request.getHeader(TRACE_ID_HEADER);
        if (traceId == null || traceId.isEmpty()) {
            traceId = generateTraceId();
        }
        MDC.put(TRACE_ID_KEY, traceId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        MDC.remove(TRACE_ID_KEY);
    }

    private String generateTraceId() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
        String timePart = sdf.format(new Date());
        int randomPart = RANDOM.nextInt(100000);
        return String.format("%s%05d", timePart, randomPart);
    }
}
