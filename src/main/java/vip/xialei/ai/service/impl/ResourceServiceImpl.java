package vip.xialei.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vip.xialei.ai.exception.BusinessException;
import vip.xialei.ai.exception.ErrorCode;
import vip.xialei.ai.model.entity.ResourceEntity;
import vip.xialei.ai.repository.ResourceMapper;
import vip.xialei.ai.service.ResourceService;

import java.util.List;

/**
 * 资源服务实现
 */
@Slf4j
@Service
public class ResourceServiceImpl implements ResourceService {

    private final ResourceMapper resourceMapper;

    public ResourceServiceImpl(ResourceMapper resourceMapper) {
        this.resourceMapper = resourceMapper;
    }

    @Override
    public ResourceEntity createResource(String code, String type, String name) {
        // 检查编码是否已存在
        ResourceEntity existing = getByCode(code);
        if (existing != null) {
            throw new BusinessException(ErrorCode.RESOURCE_ALREADY_EXISTS, "资源编码已存在");
        }

        ResourceEntity resource = new ResourceEntity();
        resource.setCode(code);
        resource.setType(type);
        resource.setName(name);
        resourceMapper.insert(resource);

        return getByCode(code);
    }

    @Override
    public List<ResourceEntity> listResources() {
        return resourceMapper.selectList(null);
    }

    @Override
    public ResourceEntity getByCode(String code) {
        LambdaQueryWrapper<ResourceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceEntity::getCode, code);
        return resourceMapper.selectOne(wrapper);
    }
}
