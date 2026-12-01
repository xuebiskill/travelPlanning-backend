package com.attraction.dto;

import com.attraction.constants.UserConstant;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "用户登录传递的信息DTO")
public class UserLoginDto {
    @Schema(description = "用户昵称", example = "xiaowu")
    @NotBlank(message = UserConstant.USERNAME_NULL)
    private String username;
    @NotBlank(message = UserConstant.PASSWORD_NULL)
    @Schema(description = "密码", example = "xxxxxxx")
    private String password;
    @NotBlank
    @Schema(description = "用户需要输入验证码才可以进行登录", example = "xwdd")
    private String code;
    @NotBlank
    @Schema(description = "uuid", example = "xwdd")
    private String uuId;
}
