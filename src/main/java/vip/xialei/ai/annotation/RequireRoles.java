package vip.xialei.ai.annotation;

import java.lang.annotation.*;

/**
 * 权限校验注解
 * 使用在Controller方法上，指定需要的角色
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRoles {

    /**
     * 需要的角色列表
     * 用户拥有列表中任意一个角色即可访问
     */
    String[] value();

    /**
     * 是否需要全部角色
     * true=用户必须拥有全部角色，false=用户拥有任意一个角色即可
     */
    boolean requireAll() default false;
}
