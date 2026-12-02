package com.attraction.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 旅游清单项 travel_list_item 映射对象，记录清单里选中的景点。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "旅游清单项")
public class TravelListItem {

    @Schema(description = "主键ID", example = "3100000000000000001")
    private Long id;

    @Schema(description = "所属清单ID", example = "3000000000000000001")
    private Long travelListId;

    @Schema(description = "景点ID", example = "2100000000000000001")
    private Long attractionId;

    @Schema(description = "排序值", example = "0")
    private Integer sort;

    @Schema(description = "用户备注")
    private String note;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "加入时间", example = "2026-12-01 21:43:41")
    private LocalDateTime createTime;
}