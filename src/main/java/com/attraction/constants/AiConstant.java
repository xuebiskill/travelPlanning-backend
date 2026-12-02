package com.attraction.constants;

/**
 * AI 景点推荐与旅游清单模块文案。
 */
public class AiConstant {

    /** 目的地不存在 */
    public static final String DESTINATION_NOT_FOUND = "目的地不存在";

    /** 目的地暂无可用景点 */
    public static final String DESTINATION_EMPTY = "该目的地暂时没有可推荐的景点";

    /** 未提供目的地 */
    public static final String DESTINATION_REQUIRED = "请告诉我想去的地方（目的地ID或名称）";

    /** AI 未能生成景点 */
    public static final String AI_ATTRACTION_EMPTY = "AI 没能生成景点，请换个说法再试试";

    /** AI 调用失败 */
    public static final String AI_CALL_FAILED = "AI 服务暂时不可用，请稍后重试";

    /** 未登录 */
    public static final String NOT_LOGIN = "登录状态已失效，请重新登录";

    /** 用户不存在 */
    public static final String USER_NOT_FOUND = "用户不存在";

    /** 所选景点不属于该目的地 */
    public static final String ATTRACTION_NOT_BELONG = "所选景点不属于该目的地";

    /** 未选择任何景点 */
    public static final String ATTRACTION_IDS_EMPTY = "请至少选择一个景点";

    /** AI 未返回内容时的兜底回复 */
    public static final String AI_DEFAULT_REPLY = "根据你的需求，为你推荐以下景点，点击即可加入旅行清单。";

    private AiConstant() {
    }
}