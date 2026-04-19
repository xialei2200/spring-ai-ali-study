package vip.xialei.ai.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;

/**
 * 短信验证码工具类
 * 模拟模式：验证码打印到日志，不真实发送
 */
public class SmsCodeUtil {

    private static final Logger log = LoggerFactory.getLogger(SmsCodeUtil.class);

    /**
     * 验证码长度
     */
    private static final int CODE_LENGTH = 6;

    /**
     * 验证码字符集
     */
    private static final String CODE_CHARS = "0123456789";

    /**
     * 随机数生成器
     */
    private static final Random RANDOM = new Random();

    /**
     * 生成6位数字验证码
     *
     * @return 验证码
     */
    public static String generateCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        }
        return code.toString();
    }

    /**
     * 发送短信（模拟模式）
     * 实际项目中应调用真实的短信服务商API
     *
     * @param phone 手机号
     * @param code  验证码
     */
    public static void sendSms(String phone, String code) {
        // 模拟模式：打印到日志
        log.info("【模拟短信发送】手机号：{}，验证码：{}，有效期：5分钟", phone, code);

        // TODO: 实际项目中替换为真实短信发送逻辑
        // 示例：阿里云短信服务
        // DysmsApi.sendSms(phone, code);
    }

    /**
     * 校验验证码格式
     *
     * @param code 验证码
     * @return true=格式正确
     */
    public static boolean validateFormat(String code) {
        if (code == null || code.length() != CODE_LENGTH) {
            return false;
        }
        return code.matches("\\d{" + CODE_LENGTH + "}");
    }
}
