package com.attraction.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 流式对话入参。
 * destinationId 与 destinationName 二选一；name 支持库中没有的地方，由 AI 生成景点后自动建档。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "AI 流式对话请求")
public class AiChatStreamDto {

    @Schema(description = "目的地ID，可选；与 destinationName 二选一", example = "2000000000000000001")
    private Long destinationId;

    @Size(max = 64, message = "目的地名称过长")
    @Schema(description = "目的地名称，可选；目的地不在库中时可直接填名称", example = "成都")
    private String destinationName;

    @Size(max = 500, message = "消息长度不能超过500字")
    @Schema(description = "用户消息，可为空；为空时默认请求推荐景点", example = "去成都玩3天，喜欢美食和人文，有什么推荐？")
    private String message;
}