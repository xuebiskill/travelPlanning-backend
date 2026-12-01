package com.attraction.mapper;

import com.attraction.dto.UserLoginDto;
import com.attraction.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {

    /** 注册 */
    int addUser(User user);

    /** 按手机号更新 */
    int updateByPhone(User user);
    /** 登录：用户名 + 密码 + 手机号 */
    User userLogin(UserLoginDto userLoginDto);
    /** 按用户名查 */
    User selectByUsername(@Param("username") String username);
    /** 按手机号查 */
    User selectByPhone(@Param("phone") String phone);
    /** 改用户名时查重：是否被「别人」占用 */
    User selectOtherByUsername(@Param("newUsername") String newUsername, @Param("phone") String phone);
    /** 按主键查 */
    User selectById(@Param("id") Long id);
}