package com.attraction.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * AI 对话推荐出参：一段总体回复 + 可勾选的景点选项。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "AI 景点推荐结果")
public class AiChatReplyVo {

    @Schema(description = "AI 总体回复", example = "根据你想看历史又想尝美食的需求，推荐以下景点。")
    private String reply;

    @Schema(description = "可勾选的景点列表")
    private List<AttractionOptionVo> attractions;
}