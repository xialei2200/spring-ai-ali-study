package vip.xialei.ai.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SmsCodeUtil单元测试
 */
class SmsCodeUtilTest {

    @Test
    void testGenerateCode() {
        String code1 = SmsCodeUtil.generateCode();
        String code2 = SmsCodeUtil.generateCode();

        // 验证长度为6
        assertEquals(6, code1.length());
        assertEquals(6, code2.length());

        // 验证都是数字
        assertTrue(code1.matches("\\d{6}"));
        assertTrue(code2.matches("\\d{6}"));

        // 验证两次生成可能不同（概率上）
        // 注意：理论上可能相同，但概率极低
    }

    @Test
    void testGenerateCode_AllDigits() {
        for (int i = 0; i < 100; i++) {
            String code = SmsCodeUtil.generateCode();
            assertTrue(code.matches("\\d{6}"), "验证码应该是6位数字: " + code);
        }
    }

    @Test
    void testValidateFormat_Valid() {
        assertTrue(SmsCodeUtil.validateFormat("123456"));
        assertTrue(SmsCodeUtil.validateFormat("000000"));
        assertTrue(SmsCodeUtil.validateFormat("999999"));
    }

    @Test
    void testValidateFormat_Invalid_Null() {
        assertFalse(SmsCodeUtil.validateFormat(null));
    }

    @Test
    void testValidateFormat_Invalid_Length() {
        assertFalse(SmsCodeUtil.validateFormat("12345"));  // 5位
        assertFalse(SmsCodeUtil.validateFormat("1234567")); // 7位
        assertFalse(SmsCodeUtil.validateFormat(""));        // 空
    }

    @Test
    void testValidateFormat_Invalid_NonDigits() {
        assertFalse(SmsCodeUtil.validateFormat("12345a"));
        assertFalse(SmsCodeUtil.validateFormat("12345 "));
        assertFalse(SmsCodeUtil.validateFormat("12 456"));
        assertFalse(SmsCodeUtil.validateFormat("abcdef"));
    }
}
