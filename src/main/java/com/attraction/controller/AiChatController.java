package com.attraction.controller;

import com.attraction.dto.AiChatDto;
import com.attraction.dto.AiChatStreamDto;
import com.attraction.service.AiChatService;
import com.attraction.vo.AiChatReplyVo;
import com.attraction.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * AI 景点推荐 / 对话接口。
 */
@RestController
@RequestMapping("/api/v1/ai-chats")
@Tag(name = "AI景点推荐", description = "基于大模型对话推荐景点，结果可勾选加入旅游清单")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;

    @PostMapping("/attraction-recommendations")
    @Operation(summary = "AI推荐景点", description = "根据目的地与用户需求，返回可勾选加入清单的景点选项")
    public Result<AiChatReplyVo> recommend(@Valid @RequestBody AiChatDto dto) {
        return Result.success(aiChatService.recommendAttractions(dto));
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "AI流式对话", description = "SSE 流式返回大模型回答。事件：message（文本片段）、"
            + "attractions（可勾选景点，仅带目的地时）、done（结束）、error（错误）")
    public SseEmitter stream(@Valid @RequestBody AiChatStreamDto dto) {
        return aiChatService.streamChat(dto);
    }
}