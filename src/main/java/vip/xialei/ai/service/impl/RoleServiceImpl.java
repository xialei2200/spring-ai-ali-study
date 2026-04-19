package vip.xialei.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vip.xialei.ai.exception.BusinessException;
import vip.xialei.ai.exception.ErrorCode;
import vip.xialei.ai.model.entity.RoleEntity;
import vip.xialei.ai.model.entity.RoleResourceEntity;
import vip.xialei.ai.repository.RoleMapper;
import vip.xialei.ai.repository.RoleResourceMapper;
import vip.xialei.ai.service.RoleService;

import java.util.List;

/**
 * 角色服务实现
 */
@Slf4j
@Service
public class RoleServiceImpl implements RoleService {

    private final RoleMapper roleMapper;
    private final RoleResourceMapper roleResourceMapper;

    public RoleServiceImpl(RoleMapper roleMapper,
                          RoleResourceMapper roleResourceMapper) {
        this.roleMapper = roleMapper;
        this.roleResourceMapper = roleResourceMapper;
    }

    @Override
    public RoleEntity createRole(String code, String name, String description) {
        // 检查编码是否已存在
        RoleEntity existing = getByCode(code);
        if (existing != null) {
            throw new BusinessException(ErrorCode.RESOURCE_ALREADY_EXISTS, "角色编码已存在");
        }

        RoleEntity role = new RoleEntity();
        role.setCode(code);
        role.setName(name);
        role.setDescription(description);
        roleMapper.insert(role);

        // 查询刚插入的角色
        return getByCode(code);
    }

    @Override
    public List<RoleEntity> listRoles() {
        return roleMapper.selectList(null);
    }

    @Override
    public void deleteRole(Long id) {
        // 检查角色是否存在
        RoleEntity role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "角色不存在");
        }

        // 删除角色
        roleMapper.deleteById(id);

        // 删除角色关联的资源
        LambdaQueryWrapper<RoleResourceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleResourceEntity::getRoleId, id);
        roleResourceMapper.delete(wrapper);
    }

    @Override
    public RoleEntity getByCode(String code) {
        LambdaQueryWrapper<RoleEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleEntity::getCode, code);
        return roleMapper.selectOne(wrapper);
    }
}
