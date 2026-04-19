package vip.xialei.ai.service;

import vip.xialei.ai.model.entity.UserEntity;
import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 创建用户
     */
    UserEntity createUser(UserEntity user);

    /**
     * 查询所有用户
     */
    List<UserEntity> listUsers();

    /**
     * 根据ID查询用户
     */
    UserEntity getUserById(Long id);

    /**
     * 根据手机号查询用户
     */
    UserEntity getUserByPhone(String phone);

    /**
     * 更新用户
     */
    UserEntity updateUser(Long id, UserEntity user);

    /**
     * 删除用户
     */
    void deleteUser(Long id);

    /**
     * 用户注册
     */
    UserEntity register(String username, String password, String phone, String email);

    /**
     * 给用户分配角色
     */
    UserEntity assignRoles(Long userId, List<String> roleCodes);
}
