package com.attraction.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 景点表 attraction 映射对象，通过 destinationId 归属于某个目的地。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "景点")
public class Attraction {

    @Schema(description = "主键ID", example = "2100000000000000001")
    private Long id;

    @Schema(description = "所属目的地ID", example = "2000000000000000001")
    private Long destinationId;

    @Schema(description = "景点名称", example = "故宫博物院")
    private String name;

    @Schema(description = "景点简介", example = "明清两代皇家宫殿建筑群")
    private String description;

    @Schema(description = "地址", example = "北京市东城区景山前街4号")
    private String address;

    @Schema(description = "分类：人文 / 自然 / 美食 / 亲子 / 休闲", example = "人文")
    private String category;

    @Schema(description = "门票价格（元），免费为0", example = "60.00")
    private BigDecimal ticketPrice;

    @Schema(description = "开放时间", example = "08:30-17:00")
    private String openTime;

    @Schema(description = "封面图地址")
    private String coverImage;

    @Schema(description = "评分，0.0-5.0", example = "4.9")
    private BigDecimal rating;

    @Schema(description = "标签，逗号分隔", example = "历史,皇家,建筑")
    private String tags;

    @Schema(description = "经度", example = "116.397026")
    private BigDecimal longitude;

    @Schema(description = "纬度", example = "39.918058")
    private BigDecimal latitude;

    @Schema(description = "排序值，越小越靠前", example = "1")
    private Integer sort;

    @Schema(description = "状态：ENABLED / DISABLED", example = "ENABLED")
    private String state;

    @Schema(description = "逻辑删除：0 未删除 / 1 已删除", example = "0")
    private Integer deleted;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "2026-12-01 21:43:41")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "2026-12-01 21:43:41")
    private LocalDateTime updateTime;
}