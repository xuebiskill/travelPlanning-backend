package com.attraction.service.impl;

import com.attraction.properties.CaptchaProperties;
import com.attraction.service.GenCodeService;
import com.attraction.utils.CaptchaUtil;
import com.attraction.utils.CodeUtil;
import com.attraction.vo.CodeVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
public class GenCodeServiceImpl implements GenCodeService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private CaptchaProperties captchaProperties;

    @Override
    public CodeVo genCode() {
        int length = Math.max(3, captchaProperties.getLength());
        String code = CodeUtil.generate(length);
        if (captchaProperties.isLogCode()) {
            log.info("图形验证码: {}", code);
        }

        String uuId = UUID.randomUUID().toString();
        long ttl = Math.max(30, captchaProperties.getTtlSeconds());
        stringRedisTemplate.opsForValue().set("code:" + uuId, code, Duration.ofSeconds(ttl));

        int width = Math.max(80, captchaProperties.getWidth());
        int height = Math.max(30, captchaProperties.getHeight());
        String image = CaptchaUtil.render(code, width, height);
        return new CodeVo(image, uuId);
    }
}
