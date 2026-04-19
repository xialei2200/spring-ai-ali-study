package vip.xialei.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import vip.xialei.ai.config.CaffeineConfig;
import vip.xialei.ai.exception.BusinessException;
import vip.xialei.ai.exception.ErrorCode;
import vip.xialei.ai.model.entity.SmsCodeEntity;
import vip.xialei.ai.repository.SmsCodeMapper;
import vip.xialei.ai.service.SmsCodeService;
import vip.xialei.ai.util.SmsCodeUtil;

import java.time.LocalDateTime;

/**
 * 短信验证码服务实现
 */
@Slf4j
@Service
public class SmsCodeServiceImpl implements SmsCodeService {

    private final SmsCodeMapper smsCodeMapper;
    private final CacheManager smsCodeCacheManager;
    private final CacheManager smsSendLockCacheManager;

    public SmsCodeServiceImpl(SmsCodeMapper smsCodeMapper,
                              CacheManager smsCodeCacheManager,
                              CacheManager smsSendLockCacheManager) {
        this.smsCodeMapper = smsCodeMapper;
        this.smsCodeCacheManager = smsCodeCacheManager;
        this.smsSendLockCacheManager = smsSendLockCacheManager;
    }

    @Override
    public void sendCode(String phone) {
        // 60秒防刷检查
        Object lock = smsSendLockCacheManager.getCache(CaffeineConfig.SMS_SEND_LOCK_CACHE).get(phone, Object.class);
        if (lock != null) {
            throw new BusinessException(ErrorCode.VERIFY_CODE_FREQUENT);
        }

        // 生成验证码
        String code = SmsCodeUtil.generateCode();

        // 存入Caffeine缓存（5分钟过期）
        smsCodeCacheManager.getCache(CaffeineConfig.SMS_CODE_CACHE).put(phone, code);

        // 存入数据库持久化
        SmsCodeEntity smsCode = new SmsCodeEntity();
        smsCode.setPhone(phone);
        smsCode.setCode(code);
        smsCode.setExpireTime(LocalDateTime.now().plusMinutes(5));
        smsCode.setUsed(0);
        smsCodeMapper.insert(smsCode);

        // 设置防刷锁（60秒）
        smsSendLockCacheManager.getCache(CaffeineConfig.SMS_SEND_LOCK_CACHE).put(phone, true);

        // 模拟发送短信
        SmsCodeUtil.sendSms(phone, code);
    }

    /**
     * 万能验证码（本地测试用）
     */
    private static final String UNIVERSAL_CODE = "123456";

    @Override
    public boolean validateCode(String phone, String code) {
        // 本地测试环境：万能验证码直接通过
        if (UNIVERSAL_CODE.equals(code)) {
            log.info("【本地测试】手机号 {} 使用万能验证码", phone);
            return true;
        }

        // 优先从缓存校验
        String cachedCode = smsCodeCacheManager.getCache(CaffeineConfig.SMS_CODE_CACHE).get(phone, String.class);
        if (cachedCode != null && cachedCode.equals(code)) {
            return true;
        }

        // 缓存不存在，查数据库
        LambdaQueryWrapper<SmsCodeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsCodeEntity::getPhone, phone)
                .eq(SmsCodeEntity::getCode, code)
                .eq(SmsCodeEntity::getUsed, 0)
                .gt(SmsCodeEntity::getExpireTime, LocalDateTime.now())
                .orderByDesc(SmsCodeEntity::getCreateTime)
                .last("LIMIT 1");

        SmsCodeEntity smsCode = smsCodeMapper.selectOne(wrapper);
        return smsCode != null;
    }

    @Override
    public void markAsUsed(String phone, String code) {
        // 从缓存移除
        smsCodeCacheManager.getCache(CaffeineConfig.SMS_CODE_CACHE).evict(phone);

        // 更新数据库
        LambdaQueryWrapper<SmsCodeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsCodeEntity::getPhone, phone)
                .eq(SmsCodeEntity::getCode, code);
        SmsCodeEntity smsCode = smsCodeMapper.selectOne(wrapper);
        if (smsCode != null) {
            smsCode.setUsed(1);
            smsCodeMapper.updateById(smsCode);
        }
    }
}
