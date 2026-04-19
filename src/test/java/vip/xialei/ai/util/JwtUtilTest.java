package vip.xialei.ai.util;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vip.xialei.ai.config.JwtConfig;
import vip.xialei.ai.model.dto.JwtUser;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JwtUtil单元测试
 */
class JwtUtilTest {

    private JwtConfig jwtConfig;

    @BeforeEach
    void setUp() {
        jwtConfig = new JwtConfig();
        jwtConfig.setSecret("your-256-bit-secret-key-for-jwt-signing-must-be-long-enough");
        jwtConfig.setIssuer("spring-ai-ali-study");
        jwtConfig.setExpiration(12 * 60 * 60 * 1000L); // 12小时
        jwtConfig.setTokenPrefix("Bearer ");
        jwtConfig.setHeaderName("Authorization");
    }

    @Test
    void testGenerateToken() {
        Long userId = 1L;
        String phone = "13800138000";
        List<String> roles = Arrays.asList("admin", "user");

        String token = JwtUtil.generateToken(userId, phone, roles, jwtConfig);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.startsWith("eyJ")); // JWT格式
    }

    @Test
    void testParseToken() {
        Long userId = 1L;
        String phone = "13800138000";
        List<String> roles = Arrays.asList("admin", "user");

        String token = JwtUtil.generateToken(userId, phone, roles, jwtConfig);
        Claims claims = JwtUtil.parseToken(token, jwtConfig);

        assertNotNull(claims);
        assertEquals(String.valueOf(userId), claims.getSubject());
        assertEquals(phone, claims.get("phone", String.class));
    }

    @Test
    void testValidateToken_Valid() {
        String token = JwtUtil.generateToken(1L, "13800138000", Arrays.asList("user"), jwtConfig);

        boolean isValid = JwtUtil.validateToken(token, jwtConfig);

        assertTrue(isValid);
    }

    @Test
    void testValidateToken_Invalid() {
        boolean isValid = JwtUtil.validateToken("invalid.token.here", jwtConfig);

        assertFalse(isValid);
    }

    @Test
    void testGetUserFromToken() {
        Long userId = 1L;
        String phone = "13800138000";
        List<String> roles = Arrays.asList("admin", "user");

        String token = JwtUtil.generateToken(userId, phone, roles, jwtConfig);
        JwtUser user = JwtUtil.getUserFromToken(token, jwtConfig);

        assertNotNull(user);
        assertEquals(userId, user.getId());
        assertEquals(phone, user.getPhone());
        assertEquals(roles, user.getRoles());
    }

    @Test
    void testGetUserIdFromToken() {
        Long userId = 123L;
        String token = JwtUtil.generateToken(userId, "13800138000", Arrays.asList("user"), jwtConfig);

        Long extractedUserId = JwtUtil.getUserIdFromToken(token, jwtConfig);

        assertEquals(userId, extractedUserId);
    }

    @Test
    void testGetPhoneFromToken() {
        String phone = "13312341234";
        String token = JwtUtil.generateToken(1L, phone, Arrays.asList("admin"), jwtConfig);

        String extractedPhone = JwtUtil.getPhoneFromToken(token, jwtConfig);

        assertEquals(phone, extractedPhone);
    }

    @Test
    void testGetRolesFromToken() {
        List<String> roles = Arrays.asList("admin", "editor", "user");
        String token = JwtUtil.generateToken(1L, "13800138000", roles, jwtConfig);

        List<String> extractedRoles = JwtUtil.getRolesFromToken(token, jwtConfig);

        assertEquals(roles, extractedRoles);
    }

    @Test
    void testRemovePrefix() {
        String tokenWithPrefix = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";

        String pureToken = JwtUtil.removePrefix(tokenWithPrefix, jwtConfig);

        assertEquals("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...", pureToken);
    }

    @Test
    void testRemovePrefix_NoPrefix() {
        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";

        String pureToken = JwtUtil.removePrefix(token, jwtConfig);

        assertEquals(token, pureToken);
    }
}
