package com.attraction.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "操作审计分页")
public class AuditLogPageVo {
    @Schema(description = "总条数", example = "23")
    private Long total;
    @Schema(description = "审计列表")
    private List<AuditLogVo> list;
}