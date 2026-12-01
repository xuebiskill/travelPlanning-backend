package com.attraction.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "用户登录所需要的验证码")
public class CodeVo {
    @Schema(description = "用户需要输入验证码才可以进行登录", example = "xwdd")
    private String code;
    @Schema(example = "xwdd")
    private String uuId;
}
