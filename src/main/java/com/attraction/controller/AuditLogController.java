package com.attraction.controller;

import com.attraction.dto.AuditLogQueryDto;
import com.attraction.service.AuditLogService;
import com.attraction.vo.AuditLogPageVo;
import com.attraction.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/audit")
@Tag(name = "操作审计")
public class AuditLogController {

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping("/my")
    @Operation(summary = "我的操作记录")
    public Result<AuditLogPageVo> my(AuditLogQueryDto query, @RequestAttribute("userId") Long userId) {
        query.setUserId(userId);
        return Result.success(auditLogService.my(query));
    }
}