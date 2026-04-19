package vip.xialei.ai.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import vip.xialei.ai.annotation.RequireRoles;
import vip.xialei.ai.model.dto.CreateRoleRequest;
import vip.xialei.ai.model.dto.Result;
import vip.xialei.ai.model.entity.RoleEntity;
import vip.xialei.ai.service.RoleService;

import java.util.List;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    /**
     * 查询所有角色
     */
    @GetMapping
    public Result<List<RoleEntity>> listRoles() {
        List<RoleEntity> roles = roleService.listRoles();
        return Result.success(roles);
    }

    /**
     * 创建角色
     * 仅管理员可访问
     */
    @PostMapping
    public Result<RoleEntity> createRole(@Valid @RequestBody CreateRoleRequest request) {
        RoleEntity role = roleService.createRole(
                request.getCode(),
                request.getName(),
                request.getDescription()
        );
        return Result.success("角色创建成功", role);
    }

    /**
     * 删除角色
     * 仅管理员可访问
     */
    @RequireRoles("admin")
    @DeleteMapping("/{id}")
    public Result<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success("角色删除成功", null);
    }
}
