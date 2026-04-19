package vip.xialei.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.xialei.ai.exception.BusinessException;
import vip.xialei.ai.exception.ErrorCode;
import vip.xialei.ai.model.entity.ResourceEntity;
import vip.xialei.ai.model.entity.RoleEntity;
import vip.xialei.ai.model.entity.RoleResourceEntity;
import vip.xialei.ai.repository.ResourceMapper;
import vip.xialei.ai.repository.RoleMapper;
import vip.xialei.ai.repository.RoleResourceMapper;
import vip.xialei.ai.service.RoleResourceService;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 角色资源绑定服务实现
 */
@Slf4j
@Service
public class RoleResourceServiceImpl implements RoleResourceService {

    private final RoleMapper roleMapper;
    private final ResourceMapper resourceMapper;
    private final RoleResourceMapper roleResourceMapper;

    public RoleResourceServiceImpl(RoleMapper roleMapper,
                                   ResourceMapper resourceMapper,
                                   RoleResourceMapper roleResourceMapper) {
        this.roleMapper = roleMapper;
        this.resourceMapper = resourceMapper;
        this.roleResourceMapper = roleResourceMapper;
    }

    @Override
    @Transactional
    public void bindResources(Long roleId, List<Long> resourceIds) {
        // 检查角色是否存在
        RoleEntity role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "角色不存在");
        }

        // 获取已绑定的资源
        Set<Long> boundResourceIds = getBoundResourceIds(roleId);

        // 绑定新的资源
        for (Long resourceId : resourceIds) {
            if (!boundResourceIds.contains(resourceId)) {
                RoleResourceEntity rr = new RoleResourceEntity();
                rr.setRoleId(roleId);
                rr.setResourceId(resourceId);
                roleResourceMapper.insert(rr);
            }
        }
    }

    @Override
    @Transactional
    public void unbindResource(Long roleId, Long resourceId) {
        LambdaQueryWrapper<RoleResourceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleResourceEntity::getRoleId, roleId)
                .eq(RoleResourceEntity::getResourceId, resourceId);
        roleResourceMapper.delete(wrapper);
    }

    @Override
    public List<ResourceEntity> getRoleResources(Long roleId) {
        // 获取角色已绑定的资源ID
        Set<Long> resourceIds = getBoundResourceIds(roleId);
        if (resourceIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询资源详情
        return resourceMapper.selectBatchIds(resourceIds);
    }

    @Override
    public RoleEntity getRole(Long roleId) {
        RoleEntity role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "角色不存在");
        }
        return role;
    }

    /**
     * 获取角色已绑定的资源ID集合
     */
    private Set<Long> getBoundResourceIds(Long roleId) {
        LambdaQueryWrapper<RoleResourceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleResourceEntity::getRoleId, roleId);
        List<RoleResourceEntity> bindings = roleResourceMapper.selectList(wrapper);
        return bindings.stream()
                .map(RoleResourceEntity::getResourceId)
                .collect(Collectors.toSet());
    }
}
