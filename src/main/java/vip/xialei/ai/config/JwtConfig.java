package vip.xialei.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT配置类
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /**
     * JWT密钥
     */
    private String secret = "your-256-bit-secret-key-for-jwt-signing-must-be-long-enough";

    /**
     * JWT签发者
     */
    private String issuer = "spring-ai-ali-study";

    /**
     * Token过期时间（毫秒），默认12小时
     */
    private Long expiration = 12 * 60 * 60 * 1000L;

    /**
     * Token前缀
     */
    private String tokenPrefix = "Bearer ";

    /**
     * 请求头名称
     */
    private String headerName = "Authorization";
}
