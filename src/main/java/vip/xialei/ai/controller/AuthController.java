package vip.xialei.ai.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import vip.xialei.ai.model.dto.*;
import vip.xialei.ai.service.AuthService;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 发送短信验证码
     */
    @PostMapping("/send-code")
    public Result<Void> sendCode(@Valid @RequestBody SendCodeRequest request) {
        // TODO: 从请求头/拦截器获取当前用户ID（暂时公开接口）
        authService.sendCode(request.getPhone());
        return Result.success("验证码已发送", null);
    }

    /**
     * 手机号登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request.getPhone(), request.getCode());
        return Result.success("登录成功", response);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<LoginResponse.UserInfo> getUserInfo(
            @RequestAttribute("userId") Long userId) {
        LoginResponse.UserInfo userInfo = authService.getUserInfo(userId);
        return Result.success(userInfo);
    }
}
