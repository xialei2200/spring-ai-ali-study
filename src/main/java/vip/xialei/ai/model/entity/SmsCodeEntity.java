package vip.xialei.ai.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 短信验证码实体
 */
@Data
@TableName("sms_code")
public class SmsCodeEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 验证码
     */
    private String code;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 是否已使用：0-否，1-是
     */
    private Integer used;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
}
