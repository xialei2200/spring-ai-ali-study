package vip.xialei.ai.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import vip.xialei.ai.model.entity.SmsCodeEntity;

/**
 * 短信验证码 Mapper
 */
@Mapper
public interface SmsCodeMapper extends BaseMapper<SmsCodeEntity> {
}
