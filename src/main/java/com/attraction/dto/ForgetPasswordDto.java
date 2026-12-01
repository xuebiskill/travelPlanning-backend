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
@Schema(description = "用户忘记密码传递来的信息")
public class ForgetPasswordDto {
    @Schema(description = "手机号", example = "15564312157")
    @NotBlank(message = UserConstant.PHONE_NULL )
    private String phone;
    @Schema(description = "密码", example = "21435645")
    @NotBlank(message = UserConstant.PASSWORD_NULL )
    private String newPassword;
    @Schema(description = "新密码", example = "12312414")
    @NotBlank(message = UserConstant.PASSWORD_NULL )
    private String confirmPassword;
}
