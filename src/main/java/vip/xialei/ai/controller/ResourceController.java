package vip.xialei.ai.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import vip.xialei.ai.annotation.RequireRoles;
import vip.xialei.ai.model.dto.CreateResourceRequest;
import vip.xialei.ai.model.dto.Result;
import vip.xialei.ai.model.entity.ResourceEntity;
import vip.xialei.ai.service.ResourceService;

import java.util.List;

/**
 * 资源管理控制器
 */
@RestController
@RequestMapping("/resources")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    /**
     * 查询所有资源
     */
    @GetMapping
    public Result<List<ResourceEntity>> listResources() {
        List<ResourceEntity> resources = resourceService.listResources();
        return Result.success(resources);
    }

    /**
     * 创建资源
     * 仅管理员可访问
     */
    @RequireRoles("admin")
    @PostMapping
    public Result<ResourceEntity> createResource(@Valid @RequestBody CreateResourceRequest request) {
        ResourceEntity resource = resourceService.createResource(
                request.getCode(),
                request.getType(),
                request.getName()
        );
        return Result.success("资源创建成功", resource);
    }
}
