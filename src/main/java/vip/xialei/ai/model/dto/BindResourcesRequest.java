package vip.xialei.ai.model.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 绑定资源请求
 */
@Data
public class BindResourcesRequest {

    /**
     * 资源ID列表
     */
    @NotEmpty(message = "资源ID列表不能为空")
    private List<Long> resourceIds;
}
