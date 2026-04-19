package vip.xialei.ai.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import vip.xialei.ai.annotation.RequireRoles;
import vip.xialei.ai.model.dto.BindResourcesRequest;
import vip.xialei.ai.model.dto.Result;
import vip.xialei.ai.model.entity.ResourceEntity;
import vip.xialei.ai.model.entity.RoleEntity;
import vip.xialei.ai.service.RoleResourceService;

import java.util.List;

/**
 * 角色资源绑定控制器
 */
@RestController
@RequestMapping("/roles")
public class RoleResourceController {

    private final RoleResourceService roleResourceService;

    public RoleResourceController(RoleResourceService roleResourceService) {
        this.roleResourceService = roleResourceService;
    }

    /**
     * 获取角色信息
     */
    @GetMapping("/{id}")
    public Result<RoleEntity> getRole(@PathVariable Long id) {
        RoleEntity role = roleResourceService.getRole(id);
        return Result.success(role);
    }

    /**
     * 获取角色已绑定的资源
     */
    @GetMapping("/{id}/resources")
    public Result<List<ResourceEntity>> getRoleResources(@PathVariable Long id) {
        List<ResourceEntity> resources = roleResourceService.getRoleResources(id);
        return Result.success(resources);
    }

    /**
     * 绑定资源到角色
     * 仅管理员可访问
     */
    @RequireRoles("admin")
    @PostMapping("/{id}/bind-resources")
    public Result<Void> bindResources(
            @PathVariable Long id,
            @Valid @RequestBody BindResourcesRequest request) {
        roleResourceService.bindResources(id, request.getResourceIds());
        return Result.success("资源绑定成功", null);
    }

    /**
     * 解绑角色资源
     * 仅管理员可访问
     */
    @RequireRoles("admin")
    @DeleteMapping("/{roleId}/unbind-resources/{resourceId}")
    public Result<Void> unbindResource(
            @PathVariable Long roleId,
            @PathVariable Long resourceId) {
        roleResourceService.unbindResource(roleId, resourceId);
        return Result.success("资源解绑成功", null);
    }
}
