package com.attraction.service;

import com.attraction.dto.ForgetPasswordDto;
import com.attraction.dto.UpdateUserDto;
import com.attraction.dto.UserLoginDto;
import com.attraction.dto.UserRegisterDto;
import com.attraction.vo.UserLoginVo;
import com.attraction.vo.UserMessageVo;
import com.attraction.vo.UserRegisterVo;
import jakarta.servlet.http.HttpServletRequest;

public interface UserService {
    UserLoginVo userLogin(UserLoginDto userLoginDto);
    UserRegisterVo userRegister(UserRegisterDto userRegisterDto);
    void userQuit(String phone);
    String forgetPassword(ForgetPasswordDto forgetPasswordDto);
    UserMessageVo selectByphone(String phone);
    UserMessageVo updateUser(UpdateUserDto updateUserDto);
}
