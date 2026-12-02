package com.attraction.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 景点推荐入参。
 * destinationId 与 destinationName 二选一：优先用 id；只传名称时，目的地不在库里也能由 AI 生成景点后建档。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "AI 景点推荐请求")
public class AiChatDto {

    @Schema(description = "目的地ID，可选；与 destinationName 二选一", example = "2000000000000000001")
    private Long destinationId;

    @Size(max = 64, message = "目的地名称过长")
    @Schema(description = "目的地名称，可选；目的地不在库中时可直接填名称", example = "成都")
    private String destinationName;

    @Size(max = 500, message = "需求描述长度不能超过500字")
    @Schema(description = "用户需求描述，可以为空", example = "想去成都吃火锅玩3天，喜欢美食和人文")
    private String message;
}