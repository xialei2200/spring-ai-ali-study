package vip.xialei.ai.service;

import vip.xialei.ai.model.entity.ResourceEntity;

import java.util.List;

/**
 * 资源服务接口
 */
public interface ResourceService {

    /**
     * 创建资源
     *
     * @param code 资源编码
     * @param type 资源类型：api/menu/button
     * @param name 资源名称
     * @return 创建的资源
     */
    ResourceEntity createResource(String code, String type, String name);

    /**
     * 查询所有资源
     *
     * @return 资源列表
     */
    List<ResourceEntity> listResources();

    /**
     * 根据编码查询资源
     *
     * @param code 资源编码
     * @return 资源
     */
    ResourceEntity getByCode(String code);
}
