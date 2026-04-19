package vip.xialei.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vip.xialei.ai.exception.BusinessException;
import vip.xialei.ai.exception.ErrorCode;
import vip.xialei.ai.model.entity.UserEntity;
import vip.xialei.ai.repository.UserMapper;
import vip.xialei.ai.service.UserService;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务实现
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public UserEntity createUser(UserEntity user) {
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);
        return user;
    }

    @Override
    public List<UserEntity> listUsers() {
        return userMapper.selectList(new LambdaQueryWrapper<>());
    }

    @Override
    public UserEntity getUserById(Long id) {
        UserEntity user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "用户不存在");
        }
        return user;
    }

    @Override
    public UserEntity getUserByPhone(String phone) {
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserEntity::getPhone, phone);
        return userMapper.selectOne(wrapper);
    }

    @Override
    public UserEntity updateUser(Long id, UserEntity user) {
        UserEntity existing = getUserById(id);

        if (user.getUsername() != null) {
            existing.setUsername(user.getUsername());
        }
        if (user.getEmail() != null) {
            existing.setEmail(user.getEmail());
        }
        if (user.getPhone() != null) {
            existing.setPhone(user.getPhone());
        }
        if (user.getStatus() != null) {
            existing.setStatus(user.getStatus());
        }
        if (user.getRoles() != null) {
            existing.setRoles(user.getRoles());
        }

        existing.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(existing);
        return existing;
    }

    @Override
    public void deleteUser(Long id) {
        UserEntity user = getUserById(id);
        userMapper.deleteById(id);
    }

    @Override
    public UserEntity register(String username, String password, String phone, String email) {
        // 检查手机号是否已注册
        UserEntity existing = getUserByPhone(phone);
        if (existing != null) {
            throw new BusinessException(ErrorCode.RESOURCE_ALREADY_EXISTS, "手机号已被注册");
        }

        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPassword(password);
        user.setPhone(phone);
        user.setEmail(email);
        user.setStatus(1);
        user.setRoles("[\"user\"]"); // 默认角色
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        userMapper.insert(user);
        return user;
    }

    @Override
    public UserEntity assignRoles(Long userId, List<String> roleCodes) {
        UserEntity user = getUserById(userId);

        try {
            String rolesJson = objectMapper.writeValueAsString(roleCodes);
            user.setRoles(rolesJson);
        } catch (JsonProcessingException e) {
            log.error("角色列表序列化失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "角色分配失败");
        }

        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        return user;
    }
}
