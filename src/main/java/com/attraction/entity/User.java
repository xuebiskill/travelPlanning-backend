package com.attraction.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "用户描述信息")
public class User {
    @Schema(description = "主键ID", example = "111242113")
    private Long id;
    @Schema(description = "用户名", example = "吴明坤")
    private String username;
    @Schema(description = "密码", example = "20030915@wmk")
    private String password;
    @Schema(description = "电话", example = "15564312157")
    private String phone;
    @Schema(description = "头像", example = "xxx.jpg")
    private String avatar;
    @Schema(description = "创建时间", example = "2026-10-10 10:26:54")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @Schema(description = "更新时间", example = "2026-10-10 10:26:54")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    @Schema(description = "状态", example = "Normal")
    private String state;
    @Schema(description = "用户权限", example = "User")
    private String role;
    @Schema(description = "旅游状态", example = "TRAVELING")
    private String travelState;
}

