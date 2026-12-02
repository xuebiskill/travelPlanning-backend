package com.attraction.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户旅游清单 travel_list 映射对象，一个用户在一个目的地只有一份清单。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "用户旅游清单")
public class TravelList {

    @Schema(description = "主键ID", example = "3000000000000000001")
    private Long id;

    @Schema(description = "用户ID", example = "1000000000000000001")
    private Long userId;

    @Schema(description = "目的地ID", example = "2000000000000000001")
    private Long destinationId;

    @Schema(description = "清单标题", example = "北京旅行清单")
    private String title;

    @Schema(description = "状态：PLANNING / TRAVELING / FINISHED", example = "PLANNING")
    private String state;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "2026-12-01 21:43:41")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "2026-12-01 21:43:41")
    private LocalDateTime updateTime;
}