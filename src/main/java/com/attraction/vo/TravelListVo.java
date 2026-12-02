package com.attraction.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户旅游清单出参：清单头 + 已选景点项。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "用户旅游清单")
public class TravelListVo {

    @Schema(description = "清单ID，未创建时为空", example = "3000000000000000001")
    private Long id;

    @Schema(description = "目的地ID", example = "2000000000000000001")
    private Long destinationId;

    @Schema(description = "目的地名称", example = "北京")
    private String destinationName;

    @Schema(description = "清单标题", example = "北京旅行清单")
    private String title;

    @Schema(description = "状态：PLANNING / TRAVELING / FINISHED", example = "PLANNING")
    private String state;

    @Schema(description = "清单项列表")
    private List<TravelListItemVo> items;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "2026-12-01 21:43:41")
    private LocalDateTime createTime;
}