package vip.xialei.ai.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创建角色请求
 */
@Data
public class CreateRoleRequest {

    /**
     * 角色编码
     */
    @NotBlank(message = "角色编码不能为空")
    private String code;

    /**
     * 角色名称
     */
    @NotBlank(message = "角色名称不能为空")
    private String name;

    /**
     * 描述
     */
    private String description;
}
