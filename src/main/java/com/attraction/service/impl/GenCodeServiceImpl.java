package com.attraction.service.impl;

import com.attraction.service.GenCodeService;
import com.attraction.utils.CaptchaUtil;
import com.attraction.utils.CodeUtil;
import com.attraction.vo.CodeVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class GenCodeServiceImpl implements GenCodeService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public CodeVo genCode() {
        String generate = CodeUtil.generate(6);
        System.out.println(generate);
        UUID uuid = UUID.randomUUID();
        String uuId = uuid.toString();
        stringRedisTemplate.opsForValue().set("code:"+uuId,generate,Duration.ofSeconds(120));
        String render = CaptchaUtil.render(generate, 150, 150);
        return new CodeVo(render,uuId);
    }
}
