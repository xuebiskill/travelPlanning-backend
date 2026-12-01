package com.attraction.mapper;

import com.attraction.dto.AuditLogDto;
import com.attraction.dto.AuditLogQueryDto;
import com.attraction.vo.AuditLogVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AuditLogMapper {
    int insert(AuditLogDto dto);
    List<AuditLogVo> selectByUser(AuditLogQueryDto query);
    long countByUser(AuditLogQueryDto query);
}