package vip.xialei.ai.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创建资源请求
 */
@Data
public class CreateResourceRequest {

    /**
     * 资源编码
     */
    @NotBlank(message = "资源编码不能为空")
    private String code;

    /**
     * 资源类型：api/menu/button
     */
    @NotBlank(message = "资源类型不能为空")
    private String type;

    /**
     * 资源名称
     */
    @NotBlank(message = "资源名称不能为空")
    private String name;
}
