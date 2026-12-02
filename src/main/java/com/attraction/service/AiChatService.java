package com.attraction.service;

import com.attraction.dto.AiChatDto;
import com.attraction.dto.AiChatStreamDto;
import com.attraction.vo.AiChatReplyVo;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * AI 景点推荐业务接口。
 */
public interface AiChatService {

    /**
     * 结合用户需求，从目的地候选景点中挑出可勾选的景点选项（非流式）。
     *
     * @param dto 目的地ID与用户需求描述
     * @return 总体回复与景点选项
     * @throws com.attraction.exception.BizException 目的地不存在、暂无景点时抛出
     */
    AiChatReplyVo recommendAttractions(AiChatDto dto);

    /**
     * 流式对话（SSE）：把大模型的回答逐段推送给前端。
     * 事件约定：message（文本片段）、attractions（可勾选景点，仅在带目的地时）、
     * done（结束）、error（错误）。
     *
     * @param dto 目的地ID（可选）与用户消息
     * @return SSE 发射器
     */
    SseEmitter streamChat(AiChatStreamDto dto);
}