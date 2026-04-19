package vip.xialei.ai.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import vip.xialei.ai.annotation.RequireRoles;
import vip.xialei.ai.model.dto.*;
import vip.xialei.ai.model.entity.UserEntity;
import vip.xialei.ai.service.UserService;
import java.util.List;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<UserEntity> register(@Valid @RequestBody RegisterRequest request) {
        UserEntity user = userService.register(
                request.getUsername(),
                request.getPassword(),
                request.getPhone(),
                request.getEmail()
        );
        return Result.success("注册成功", user);
    }

    /**
     * 创建用户（管理员）
     */
    @RequireRoles("admin")
    @PostMapping
    public Result<UserEntity> createUser(@RequestBody UserEntity user) {
        UserEntity created = userService.createUser(user);
        return Result.success("用户创建成功", created);
    }

    /**
     * 查询所有用户
     */
    @GetMapping
    public Result<List<UserEntity>> listUsers() {
        List<UserEntity> users = userService.listUsers();
        return Result.success(users);
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public Result<UserEntity> getUser(@PathVariable Long id) {
        UserEntity user = userService.getUserById(id);
        return Result.success(user);
    }

    /**
     * 更新用户（管理员）
     */
    @RequireRoles("admin")
    @PutMapping("/{id}")
    public Result<UserEntity> updateUser(
            @PathVariable Long id,
            @RequestBody UserEntity user) {
        UserEntity updated = userService.updateUser(id, user);
        return Result.success("用户更新成功", updated);
    }

    /**
     * 删除用户（管理员）
     */
    @RequireRoles("admin")
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("用户删除成功", null);
    }

    /**
     * 给用户分配角色（管理员）
     */
    @RequireRoles("admin")
    @PostMapping("/{id}/roles")
    public Result<UserEntity> assignRoles(
            @PathVariable Long id,
            @Valid @RequestBody AssignRolesRequest request) {
        UserEntity user = userService.assignRoles(id, request.getRoleCodes());
        return Result.success("角色分配成功", user);
    }
}
