package com.attraction.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 全国旅游地区目录 region 映射对象，前端从这里选择省市再加入 destination。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "全国旅游地区目录项")
public class Region {

    @Schema(description = "主键ID", example = "2001")
    private Long id;

    @Schema(description = "地区名称", example = "成都")
    private String name;

    @Schema(description = "类型：PROVINCE 省级 / CITY 城市", example = "CITY")
    private String type;

    @Schema(description = "所属省级行政区", example = "四川")
    private String province;

    @Schema(description = "一句话简介")
    private String summary;

    @Schema(description = "排序值", example = "101")
    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "2026-12-01 21:43:41")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "2026-12-01 21:43:41")
    private LocalDateTime updateTime;
}