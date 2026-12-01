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
@Schema(description = "用户注册所传递的信息")
public class UserRegisterDto {
    @NotBlank(message = UserConstant.USERNAME_NULL)
    @Schema(description = "用户昵称")
    private String username;
    @NotBlank(message = UserConstant.PASSWORD_NULL)
    @Schema(description = "密码")
    private String password;
    @Schema(description = "电话号码")
    @NotBlank(message = UserConstant.PHONE_NULL )
    private String phone;
}
