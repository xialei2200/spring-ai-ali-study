package vip.xialei.ai.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import vip.xialei.ai.model.entity.RoleResourceEntity;

/**
 * 角色资源关联 Mapper
 */
@Mapper
public interface RoleResourceMapper extends BaseMapper<RoleResourceEntity> {
}
