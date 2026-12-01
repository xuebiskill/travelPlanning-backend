package com.attraction.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
@Schema(description = "操作审计查询参数")
public class AuditLogQueryDto {
    @Schema(description = "用户ID", example = "4")
    private Long userId;
    @Schema(description = "模块", example = "comment")
    private String module;
    @Schema(description = "页码", example = "1")
    private Integer page = 1;
    @Schema(description = "每页数量", example = "20")
    private Integer size = 20;
    @Schema(description = "偏移量", hidden = true)
    private Integer offset;
    @Schema(description = "开始时间", example = "2026-11-13 00:00:00")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime start;
    @Schema(description = "结束时间", example = "2026-11-14 00:00:00")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime end;
}