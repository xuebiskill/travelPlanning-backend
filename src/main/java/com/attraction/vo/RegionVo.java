package com.attraction.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 全国地区目录出参，只暴露前端选择需要的字段。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "全国旅游地区目录项")
public class RegionVo {

    @Schema(description = "地区ID", example = "2001")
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
}