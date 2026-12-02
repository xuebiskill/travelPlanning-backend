package com.attraction.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * AI 推荐结果里的单个景点选项，reason 为模型给出的推荐理由。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "可选景点")
public class AttractionOptionVo {

    @Schema(description = "景点ID", example = "2100000000000000001")
    private Long id;

    @Schema(description = "所属目的地ID", example = "2000000000000000001")
    private Long destinationId;

    @Schema(description = "景点名称", example = "故宫博物院")
    private String name;

    @Schema(description = "景点简介", example = "明清两代皇家宫殿建筑群")
    private String description;

    @Schema(description = "地址", example = "北京市东城区景山前街4号")
    private String address;

    @Schema(description = "分类", example = "人文")
    private String category;

    @Schema(description = "门票价格（元）", example = "60.00")
    private BigDecimal ticketPrice;

    @Schema(description = "开放时间", example = "08:30-17:00")
    private String openTime;

    @Schema(description = "封面图地址")
    private String coverImage;

    @Schema(description = "评分", example = "4.9")
    private BigDecimal rating;

    @Schema(description = "标签", example = "历史,皇家,建筑")
    private String tags;

    @Schema(description = "经度", example = "116.397026")
    private BigDecimal longitude;

    @Schema(description = "纬度", example = "39.918058")
    private BigDecimal latitude;

    @Schema(description = "推荐理由", example = "适合喜欢历史与古建筑的行程")
    private String reason;
}