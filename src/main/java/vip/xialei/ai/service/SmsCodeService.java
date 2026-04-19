package vip.xialei.ai.service;

/**
 * 短信验证码服务接口
 */
public interface SmsCodeService {

    /**
     * 发送验证码
     *
     * @param phone 手机号
     */
    void sendCode(String phone);

    /**
     * 校验验证码
     *
     * @param phone 手机号
     * @param code  验证码
     * @return true=校验通过
     */
    boolean validateCode(String phone, String code);

    /**
     * 使用验证码（标记为已使用）
     *
     * @param phone 手机号
     * @param code  验证码
     */
    void markAsUsed(String phone, String code);
}
