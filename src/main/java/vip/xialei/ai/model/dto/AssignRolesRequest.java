package vip.xialei.ai.model.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 用户分配角色请求
 */
@Data
public class AssignRolesRequest {

    /**
     * 角色编码列表
     */
    @NotEmpty(message = "角色列表不能为空")
    private List<String> roleCodes;
}
