package vip.xialei.ai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vip.xialei.ai.config.JwtConfig;
import vip.xialei.ai.exception.BusinessException;
import vip.xialei.ai.model.dto.LoginResponse;
import vip.xialei.ai.model.entity.UserEntity;
import vip.xialei.ai.repository.RoleMapper;
import vip.xialei.ai.repository.UserMapper;
import vip.xialei.ai.service.impl.AuthServiceImpl;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * AuthService单元测试
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private RoleMapper roleMapper;

    @Mock
    private SmsCodeService smsCodeService;

    private JwtConfig jwtConfig;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        jwtConfig = new JwtConfig();
        jwtConfig.setSecret("your-256-bit-secret-key-for-jwt-signing-must-be-long-enough");
        jwtConfig.setIssuer("spring-ai-ali-study");
        jwtConfig.setExpiration(12 * 60 * 60 * 1000L);
        jwtConfig.setTokenPrefix("Bearer ");
        jwtConfig.setHeaderName("Authorization");

        authService = new AuthServiceImpl(userMapper, roleMapper, smsCodeService, jwtConfig);
    }

    @Test
    void testLogin_Success_NewUser() {
        String phone = "13800138000";
        String code = "123456";

        // Mock验证码校验通过
        when(smsCodeService.validateCode(phone, code)).thenReturn(true);

        // Mock用户不存在（新建用户）
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        LoginResponse response = authService.login(phone, code);

        assertNotNull(response);
        assertNotNull(response.getToken());
        assertNotNull(response.getUser());
        assertEquals(phone, response.getUser().getPhone());

        verify(smsCodeService).validateCode(phone, code);
        verify(smsCodeService).markAsUsed(phone, code);
        verify(userMapper).insert(any(UserEntity.class));
    }

    @Test
    void testLogin_Success_ExistingUser() {
        String phone = "13800138000";
        String code = "123456";

        UserEntity existingUser = new UserEntity();
        existingUser.setId(1L);
        existingUser.setPhone(phone);
        existingUser.setUsername(phone);
        existingUser.setRoles("[\"user\"]");
        existingUser.setStatus(1);

        // Mock验证码校验通过
        when(smsCodeService.validateCode(phone, code)).thenReturn(true);

        // Mock用户已存在
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existingUser);

        LoginResponse response = authService.login(phone, code);

        assertNotNull(response);
        assertNotNull(response.getToken());
        assertEquals(1L, response.getUser().getId());
        assertEquals(phone, response.getUser().getPhone());

        verify(smsCodeService).validateCode(phone, code);
        verify(smsCodeService).markAsUsed(phone, code);
    }

    @Test
    void testLogin_InvalidCode() {
        String phone = "13800138000";
        String code = "wrong";

        when(smsCodeService.validateCode(phone, code)).thenReturn(false);

        assertThrows(BusinessException.class, () -> authService.login(phone, code));
    }

    @Test
    void testLogin_AdminUser() {
        String adminPhone = "13312341234";
        String code = "123456";

        UserEntity adminUser = new UserEntity();
        adminUser.setId(1L);
        adminUser.setPhone(adminPhone);
        adminUser.setUsername("admin");
        adminUser.setRoles("[\"admin\"]");
        adminUser.setStatus(1);

        when(smsCodeService.validateCode(adminPhone, code)).thenReturn(true);
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(adminUser);

        LoginResponse response = authService.login(adminPhone, code);

        assertNotNull(response);
        assertTrue(response.getUser().getRoles().contains("admin"));
    }

    @Test
    void testLogin_DisabledAccount() {
        String phone = "13800138000";
        String code = "123456";

        UserEntity disabledUser = new UserEntity();
        disabledUser.setId(1L);
        disabledUser.setPhone(phone);
        disabledUser.setStatus(0); // 禁用

        when(smsCodeService.validateCode(phone, code)).thenReturn(true);
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(disabledUser);

        assertThrows(BusinessException.class, () -> authService.login(phone, code));
    }

    @Test
    void testGetUserInfo_Success() {
        Long userId = 1L;

        UserEntity user = new UserEntity();
        user.setId(userId);
        user.setPhone("13800138000");
        user.setUsername("testuser");
        user.setRoles("[\"user\", \"editor\"]");

        when(userMapper.selectById(userId)).thenReturn(user);

        LoginResponse.UserInfo userInfo = authService.getUserInfo(userId);

        assertNotNull(userInfo);
        assertEquals(userId, userInfo.getId());
        assertEquals("13800138000", userInfo.getPhone());
        assertEquals(Arrays.asList("user", "editor"), userInfo.getRoles());
    }

    @Test
    void testGetUserInfo_NotFound() {
        Long userId = 999L;

        when(userMapper.selectById(userId)).thenReturn(null);

        assertThrows(BusinessException.class, () -> authService.getUserInfo(userId));
    }
}
