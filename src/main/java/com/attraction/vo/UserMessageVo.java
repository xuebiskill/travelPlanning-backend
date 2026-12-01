package com.attraction.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "用户信息")
public class UserMessageVo {
    @Schema(description = "用户名", example = "吴明坤")
    private String username;
    @Schema(description = "电话", example = "15564312157")
    private String phone;
    @Schema(description = "头像", example = "xxx.jpg")
    private String avatar;
    @Schema(description = "用户 ID", example = "4214352332")
    private Long id;
    @Schema(description = "角色", example = "Admin")
    private String role;
}
