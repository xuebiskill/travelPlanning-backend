package com.attraction.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "用户修改自己信息传来的数据")
public class UpdateUserDto {
    @Schema(description = "新用户名，不改就不传")
    private String username;
    @Schema(description = "新密码，不改就不传")
    private String newPassword;
    @Schema(description = "确认新密码，改密码时必传")
    private String confirmPassword;
    @Schema(description = "头像")
    private String avatar;
}