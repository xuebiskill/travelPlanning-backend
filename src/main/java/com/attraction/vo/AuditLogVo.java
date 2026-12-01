package com.attraction.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "操作审计信息")
public class AuditLogVo {
    @Schema(description = "日志ID", example = "1")
    private Long id;
    @Schema(description = "链路ID", example = "a1b2c3")
    private String traceId;
    @Schema(description = "用户ID", example = "4")
    private Long userId;
    @Schema(description = "用户名", example = "xiaowu")
    private String username;
    @Schema(description = "模块", example = "comment")
    private String module;
    @Schema(description = "操作", example = "发表评论")
    private String action;
    @Schema(description = "方法", example = "CommentController.create(..)")
    private String method;
    @Schema(description = "请求地址", example = "/comment")
    private String uri;
    @Schema(description = "客户端IP", example = "127.0.0.1")
    private String ip;
    @Schema(description = "脱敏后的请求参数")
    private String params;
    @Schema(description = "业务状态码", example = "1")
    private Integer resultCode;
    @Schema(description = "是否成功", example = "true")
    private Boolean success;
    @Schema(description = "耗时毫秒", example = "23")
    private Long cost;
    @Schema(description = "创建时间", example = "2026-11-13 22:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}