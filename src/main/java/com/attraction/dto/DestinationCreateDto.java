package com.attraction.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 把选中的地区加入 destination 的入参（支持多选）。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "选择地区加入目的地请求")
public class DestinationCreateDto {

    @NotEmpty(message = "请至少选择一个地区")
    @Schema(description = "选中的地区ID列表", example = "[2001,2008,2030]")
    private List<Long> regionIds;
}