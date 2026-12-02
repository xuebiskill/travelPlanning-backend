package com.attraction.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 目的地表 destination 映射对象，代表“先去哪个旅游地”，如北京、上海。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "旅游目的地")
public class Destination {

    @Schema(description = "主键ID", example = "2000000000000000001")
    private Long id;

    @Schema(description = "目的地名称", example = "北京")
    private String name;

    @Schema(description = "国家", example = "中国")
    private String country;

    @Schema(description = "省份/直辖市", example = "北京市")
    private String province;

    @Schema(description = "城市", example = "北京")
    private String city;

    @Schema(description = "简介", example = "六朝古都")
    private String summary;

    @Schema(description = "封面图地址")
    private String coverImage;

    @Schema(description = "是否热门：1 热门 / 0 普通", example = "1")
    private Integer hot;

    @Schema(description = "状态：ENABLED / DISABLED", example = "ENABLED")
    private String state;

    @Schema(description = "排序值，越小越靠前", example = "1")
    private Integer sort;

    @Schema(description = "逻辑删除：0 未删除 / 1 已删除", example = "0")
    private Integer deleted;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "2026-12-01 21:43:41")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "2026-12-01 21:43:41")
    private LocalDateTime updateTime;
}