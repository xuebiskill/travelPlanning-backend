package com.attraction.controller;
import com.attraction.annotation.AuditLog;
import com.attraction.dto.*;
import com.attraction.service.GenCodeService;
import com.attraction.utils.CaptchaUtil;
import com.attraction.utils.CodeUtil;
import com.attraction.vo.*;
import com.attraction.service.UserService;
import com.attraction.utils.ThreadLocalUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;


@Slf4j
@RestController
@RequestMapping("/user")
@Tag(name = "用户基本操作", description = "用户CRUD接口")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private GenCodeService genCodeService;

    @PostMapping("/register")
    @Operation(summary = "注册", description = "用户进行注册")
    public Result<UserRegisterVo> userRegister(@Valid @RequestBody UserRegisterDto userRegisterDto){
        log.info("用户进行注册");
        UserRegisterVo userRegisterVo = userService.userRegister(userRegisterDto);
        return Result.success(userRegisterVo);
    }

    @PostMapping("/login")
    @Operation(summary = "登录", description = "用户进行登录")
    public Result<UserLoginVo> userLogin(@Valid @RequestBody UserLoginDto userLoginDto){
        log.info("用户进行登录");
        UserLoginVo userLoginVo = userService.userLogin(userLoginDto);
        return Result.success(userLoginVo);
    }

    @PutMapping ("/forget")
    @Operation(summary = "忘记密码", description = "用户重新修改密码")
    public Result<String> forgetPassword(@Valid @RequestBody ForgetPasswordDto forgetPasswordDto){
        log.info("用户修改密码");
        String forgetPassword = userService.forgetPassword(forgetPasswordDto);
        return Result.success(forgetPassword);
    }


    @AuditLog(module = "user", action = "退出登录")
    @DeleteMapping("/quit")
    @Operation(summary = "退出登录", description = "用户退出登录")
    public Result<String> userQuit(){
        log.info("用户退出登录");
        String phone = ThreadLocalUtil.get();
        System.out.println(phone);
        userService.userQuit(phone);
        return Result.success("退出成功");
    }

    @AuditLog(module = "user", action = "查询个人信息")
    @GetMapping("/getMessage")
    @Operation(summary = "查询个人信息", description = "用户查询个人信息")
    public Result<UserMessageVo> userMessage(){
        String phone = ThreadLocalUtil.get();
        UserMessageVo userMessageVo = userService.selectByphone(phone);
        return Result.success(userMessageVo);
    }

    @AuditLog(module = "user", action = "修改个人信息")
    @PatchMapping("/update")
    @Operation(summary = "修改个人信息", description = "用户修改个人信息")
    public Result<UserMessageVo> updateUser(@RequestBody UpdateUserDto updateUserDto){
        UserMessageVo userMessageVo = userService.updateUser(updateUserDto);
        return Result.success(userMessageVo);
    }


    @GetMapping("/code")
    @Operation(summary = "验证码生成", description = "用户登录所需要的验证码")
    public Result<CodeVo> genCode(){
        CodeVo code = genCodeService.genCode();
        return Result.success(code);
    }
}
