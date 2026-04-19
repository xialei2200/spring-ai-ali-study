package vip.xialei.ai.model.dto;

import lombok.Data;

import java.util.List;

/**
 * JWT用户信息
 */
@Data
public class JwtUser {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 角色列表
     */
    private List<String> roles;
}
