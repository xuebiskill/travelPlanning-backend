package com.attraction.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 把 AI 推荐的景点加入个人清单的入参。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "加入旅游清单请求")
public class TravelListAddDto {

    @NotNull(message = "目的地不能为空")
    @Schema(description = "目的地ID", example = "2000000000000000001")
    private Long destinationId;

    @NotEmpty(message = "请至少选择一个景点")
    @Schema(description = "勾选的景点ID列表", example = "[2100000000000000001,2100000000000000003]")
    private List<Long> attractionIds;
}