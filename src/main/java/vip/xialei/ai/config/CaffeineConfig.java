package vip.xialei.ai.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Caffeine缓存配置类
 */
@Configuration
public class CaffeineConfig {

    /**
     * 短信验证码缓存名称
     */
    public static final String SMS_CODE_CACHE = "smsCodeCache";

    /**
     * 60秒防刷缓存名称
     */
    public static final String SMS_SEND_LOCK_CACHE = "smsSendLockCache";

    /**
     * 创建Caffeine缓存实例
     * 短信验证码：5分钟过期
     */
    @Bean
    public Caffeine<Object, Object> smsCodeCaffeine() {
        return Caffeine.newBuilder()
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .maximumSize(10_000);
    }

    /**
     * 创建防刷锁缓存实例
     * 60秒内不能重复发送
     */
    @Bean
    public Caffeine<Object, Object> smsSendLockCaffeine() {
        return Caffeine.newBuilder()
                .expireAfterWrite(60, TimeUnit.SECONDS)
                .maximumSize(100_000);
    }

    /**
     * 短信验证码缓存管理器
     */
    @Bean
    public CacheManager smsCodeCacheManager(Caffeine<Object, Object> smsCodeCaffeine) {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(SMS_CODE_CACHE);
        cacheManager.setCaffeine(smsCodeCaffeine);
        return cacheManager;
    }

    /**
     * 防刷锁缓存管理器
     */
    @Bean
    public CacheManager smsSendLockCacheManager(Caffeine<Object, Object> smsSendLockCaffeine) {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(SMS_SEND_LOCK_CACHE);
        cacheManager.setCaffeine(smsSendLockCaffeine);
        return cacheManager;
    }
}
