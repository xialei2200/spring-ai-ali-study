package vip.xialei.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.xialei.ai.config.JwtConfig;
import vip.xialei.ai.exception.BusinessException;
import vip.xialei.ai.exception.ErrorCode;
import vip.xialei.ai.model.dto.LoginResponse;
import vip.xialei.ai.model.entity.RoleEntity;
import vip.xialei.ai.model.entity.UserEntity;
import vip.xialei.ai.repository.RoleMapper;
import vip.xialei.ai.repository.UserMapper;
import vip.xialei.ai.service.AuthService;
import vip.xialei.ai.service.SmsCodeService;
import vip.xialei.ai.util.JwtUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * 认证服务实现
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final SmsCodeService smsCodeService;
    private final JwtConfig jwtConfig;
    private final ObjectMapper objectMapper;

    public AuthServiceImpl(UserMapper userMapper,
                          RoleMapper roleMapper,
                          SmsCodeService smsCodeService,
                          JwtConfig jwtConfig) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.smsCodeService = smsCodeService;
        this.jwtConfig = jwtConfig;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void sendCode(String phone) {
        smsCodeService.sendCode(phone);
    }

    @Override
    @Transactional
    public LoginResponse login(String phone, String code) {
        // 校验验证码
        if (!smsCodeService.validateCode(phone, code)) {
            throw new BusinessException(ErrorCode.VERIFY_CODE_ERROR);
        }

        // 标记验证码已使用
        smsCodeService.markAsUsed(phone, code);

        // 查询用户，不存在则自动注册
        UserEntity user = getOrCreateUser(phone);

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
        }

        // 生成JWT Token
        List<String> roles = parseRoles(user.getRoles());
        String token = JwtUtil.generateToken(user.getId(), phone, roles, jwtConfig);

        // 构建响应
        return LoginResponse.builder()
                .token(token)
                .user(LoginResponse.UserInfo.builder()
                        .id(user.getId())
                        .phone(phone)
                        .username(user.getUsername())
                        .roles(roles)
                        .build())
                .build();
    }

    @Override
    public LoginResponse.UserInfo getUserInfo(Long userId) {
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);
        }

        return LoginResponse.UserInfo.builder()
                .id(user.getId())
                .phone(user.getPhone())
                .username(user.getUsername())
                .roles(parseRoles(user.getRoles()))
                .build();
    }

    /**
     * 获取或创建用户
     * 首次登录时自动注册
     */
    private UserEntity getOrCreateUser(String phone) {
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserEntity::getPhone, phone);
        UserEntity user = userMapper.selectOne(wrapper);

        if (user == null) {
            // 新用户自动注册
            user = new UserEntity();
            user.setUsername(phone);
            user.setPhone(phone);
            user.setPassword(""); // 短信登录不需要密码
            user.setStatus(1);
            // 默认角色
            user.setRoles("[\"user\"]");
            userMapper.insert(user);

            // 如果是管理员手机号，自动分配admin角色
            if ("13312341234".equals(phone)) {
                user.setRoles("[\"admin\"]");
                userMapper.updateById(user);
            }
        }

        return user;
    }

    /**
     * 解析角色JSON
     */
    private List<String> parseRoles(String rolesJson) {
        if (rolesJson == null || rolesJson.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(rolesJson, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            log.error("解析角色失败: {}", rolesJson, e);
            return new ArrayList<>();
        }
    }
}
