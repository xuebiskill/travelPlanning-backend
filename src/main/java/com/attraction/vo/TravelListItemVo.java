package com.attraction.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 清单项出参，联表带出景点名称、封面与地址，前端直接渲染。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "旅游清单项")
public class TravelListItemVo {

    @Schema(description = "清单项ID", example = "3100000000000000001")
    private Long id;

    @Schema(description = "景点ID", example = "2100000000000000001")
    private Long attractionId;

    @Schema(description = "景点名称", example = "故宫博物院")
    private String attractionName;

    @Schema(description = "封面图地址")
    private String coverImage;

    @Schema(description = "地址", example = "北京市东城区景山前街4号")
    private String address;

    @Schema(description = "经度", example = "116.397026")
    private BigDecimal longitude;

    @Schema(description = "纬度", example = "39.918058")
    private BigDecimal latitude;

    @Schema(description = "排序值", example = "0")
    private Integer sort;

    @Schema(description = "用户备注")
    private String note;
}