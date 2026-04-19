package vip.xialei.ai.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置
 */
@Configuration
@MapperScan("vip.xialei.ai.repository")
public class MyBatisPlusConfig {
}
