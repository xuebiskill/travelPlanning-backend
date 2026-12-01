package com.attraction.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "用户注册成功返回")
public class UserLoginVo {
    @Schema(description = "用户注册成功拿到的token")
    private String token;
    @Schema(description = "用户权限", example = "User")
    private String role;
}
