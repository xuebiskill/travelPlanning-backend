package com.attraction.service;

import com.attraction.dto.AuditLogDto;
import com.attraction.dto.AuditLogQueryDto;
import com.attraction.vo.AuditLogPageVo;

public interface AuditLogService {
    void save(AuditLogDto dto);
    AuditLogPageVo my(AuditLogQueryDto query);
}