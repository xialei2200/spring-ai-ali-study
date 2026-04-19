package vip.xialei.ai.service;

import vip.xialei.ai.model.entity.RoleEntity;

import java.util.List;

/**
 * 角色服务接口
 */
public interface RoleService {

    /**
     * 创建角色
     *
     * @param code        角色编码
     * @param name        角色名称
     * @param description 描述
     * @return 创建的角色
     */
    RoleEntity createRole(String code, String name, String description);

    /**
     * 查询所有角色
     *
     * @return 角色列表
     */
    List<RoleEntity> listRoles();

    /**
     * 删除角色
     *
     * @param id 角色ID
     */
    void deleteRole(Long id);

    /**
     * 根据编码查询角色
     *
     * @param code 角色编码
     * @return 角色
     */
    RoleEntity getByCode(String code);
}
