package com.attraction.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 目的地列表出参，只暴露前端需要展示的字段。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "旅游目的地")
public class DestinationVo {

    @Schema(description = "目的地ID", example = "2000000000000000001")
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
}