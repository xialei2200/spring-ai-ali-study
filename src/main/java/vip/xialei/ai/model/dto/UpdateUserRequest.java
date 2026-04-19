package vip.xialei.ai.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 更新用户请求
 */
@Data
public class UpdateUserRequest {

    /**
     * 用户名
     */
    private String username;

    /**
     * 邮箱
     */
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 手机号
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 状态（0:禁用 1:启用）
     */
    private Integer status;

    /**
     * 角色列表，JSON格式
     */
    private String roles;
}
