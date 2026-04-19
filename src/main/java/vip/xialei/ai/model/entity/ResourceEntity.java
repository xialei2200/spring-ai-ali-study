package vip.xialei.ai.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 资源实体
 */
@Data
@TableName("resource")
public class ResourceEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 资源编码，如 user:create, menu:userManage
     */
    private String code;

    /**
     * 资源类型：api/menu/button
     */
    private String type;

    /**
     * 资源名称
     */
    private String name;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
}
