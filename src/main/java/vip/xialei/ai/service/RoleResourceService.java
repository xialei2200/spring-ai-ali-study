package vip.xialei.ai.service;

import vip.xialei.ai.model.entity.ResourceEntity;
import vip.xialei.ai.model.entity.RoleEntity;

import java.util.List;

/**
 * 角色资源绑定服务接口
 */
public interface RoleResourceService {

    /**
     * 绑定资源到角色
     *
     * @param roleId      角色ID
     * @param resourceIds 资源ID列表
     */
    void bindResources(Long roleId, List<Long> resourceIds);

    /**
     * 解绑角色资源
     *
     * @param roleId     角色ID
     * @param resourceId 资源ID
     */
    void unbindResource(Long roleId, Long resourceId);

    /**
     * 获取角色已绑定的资源
     *
     * @param roleId 角色ID
     * @return 资源列表
     */
    List<ResourceEntity> getRoleResources(Long roleId);

    /**
     * 获取角色信息
     *
     * @param roleId 角色ID
     * @return 角色信息
     */
    RoleEntity getRole(Long roleId);
}
