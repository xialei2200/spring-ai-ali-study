package vip.xialei.ai.service;

import vip.xialei.ai.model.dto.LoginResponse;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 发送验证码
     *
     * @param phone 手机号
     */
    void sendCode(String phone);

    /**
     * 手机号登录
     *
     * @param phone 手机号
     * @param code  验证码
     * @return 登录响应（包含Token和用户信息）
     */
    LoginResponse login(String phone, String code);

    /**
     * 获取当前用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    LoginResponse.UserInfo getUserInfo(Long userId);
}
