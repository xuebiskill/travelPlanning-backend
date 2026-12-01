package com.attraction.service.impl;

import com.attraction.dto.AuditLogDto;
import com.attraction.dto.AuditLogQueryDto;
import com.attraction.mapper.AuditLogMapper;
import com.attraction.service.AuditLogService;
import com.attraction.utils.SnowflakeUtil;
import com.attraction.vo.AuditLogPageVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AuditLogServiceImpl implements AuditLogService {

    @Autowired
    private AuditLogMapper auditLogMapper;

    @Async("auditExecutor")
    @Override
    public void save(AuditLogDto dto) {
        try {
            dto.setId(SnowflakeUtil.nextId());
            auditLogMapper.insert(dto);
        } catch (Exception e) {
            log.warn("审计日志保存失败：{}", e.getMessage());
        }
    }

    @Override
    public AuditLogPageVo my(AuditLogQueryDto query) {
        if (query.getPage() == null || query.getPage() < 1) query.setPage(1);
        if (query.getSize() == null || query.getSize() < 1) query.setSize(20);
        if (query.getSize() > 50) query.setSize(50);
        query.setOffset((query.getPage() - 1) * query.getSize());
        AuditLogPageVo vo = new AuditLogPageVo();
        vo.setTotal(auditLogMapper.countByUser(query));
        vo.setList(auditLogMapper.selectByUser(query));
        return vo;
    }
}