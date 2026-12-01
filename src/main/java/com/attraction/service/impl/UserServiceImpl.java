package com.attraction.service.impl;

import com.attraction.constants.RedisCountConstant;
import com.attraction.constants.UserConstant;
import com.attraction.dto.*;
import com.attraction.entity.User;
import com.attraction.enums.PasswordStrength;
import com.attraction.enums.TravelState;
import com.attraction.enums.UserRole;
import com.attraction.enums.UserState;
import com.attraction.exception.*;
import com.attraction.mapper.UserMapper;
import com.attraction.service.UserService;
import com.attraction.utils.*;
import com.attraction.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /* ==================== 注册 ==================== */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserRegisterVo userRegister(UserRegisterDto userRegisterDto) {
        String username = userRegisterDto.getUsername().trim();
        String phone = userRegisterDto.getPhone().trim();
        if (!UsernameUtil.isValid(username)) {
            throw new RegisterErrorException(UserConstant.ACCOUT_ERROR);
        }
        if (userMapper.selectByUsername(username) != null) {
            throw new RegisterErrorException(UserConstant.ACCOUT_REPEAT);
        }
        if (PasswordStrength.WEAK.equals(PasswordValidatorUtil.checkPasswordStrength(userRegisterDto.getPassword()))) {
            throw new RegisterErrorException(UserConstant.PASSWORD_WEAK);
        }
        if (!PhoneNumberValidatorUtil.isValidPhoneNumber(phone)) {
            throw new PhoneErrorException(UserConstant.PHONE_ERROR);
        }
        if (userMapper.selectByPhone(phone) != null) {
            throw new PhoneErrorException(UserConstant.PHONE_EXIST);
        }
        User user = new User();
        user.setId(SnowflakeUtil.nextId());
        user.setUsername(username);
        user.setPassword(DigestUtils.md5DigestAsHex(userRegisterDto.getPassword().getBytes()));
        user.setPhone(phone);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setState(UserState.NORMAL.name());
        user.setRole(UserRole.USER.name());
        user.setAvatar(null);
        user.setTravelState(String.valueOf(TravelState.PLANNING));
        try {
            userMapper.addUser(user);
        } catch (DuplicateKeyException e) {
            throw new RegisterErrorException(UserConstant.ACCOUT_REPEAT);
        }
        String token = buildToken(user);
        stringRedisTemplate.opsForValue().set(
                RedisCountConstant.userToken(phone), token,
                RedisCountConstant.TOKEN_TTL_HOURS, TimeUnit.HOURS);
        UserRegisterVo vo = new UserRegisterVo();
        vo.setToken(token);
        return vo;
    }

    @Override
    public UserLoginVo userLogin(UserLoginDto userLoginDto) {
        String captchaId = userLoginDto.getUuId();
        String captchaCode = userLoginDto.getCode();
        if (captchaCode == null || captchaCode.isBlank()
                || captchaId == null || captchaId.isBlank()) {
            throw new LoginErrorException(UserConstant.CODE_NONEEXIST);
        }
        String captchaKey = "code:" + captchaId;
        String storeCode = stringRedisTemplate.opsForValue().get(captchaKey);
        if (storeCode == null) {
            throw new LoginErrorException(UserConstant.CODE_NONEEXIST);
        }
        /* 取出即作废：同一张验证码只能用一次，防止被拿来反复试密码 */
        stringRedisTemplate.delete(captchaKey);
        if (!CodeUtil.matches(storeCode, captchaCode)) {
            throw new LoginErrorException(UserConstant.CODE_ERROR);
        }
        String username = userLoginDto.getUsername();
        String rawPassword = userLoginDto.getPassword();
        if (username == null || username.isBlank()) {
            throw new RegisterErrorException(UserConstant.ACCOUT_ERROR);
        }
        username = username.trim();
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new LoginErrorException(UserConstant.PASSWORD_NULL);
        }
        userLoginDto.setUsername(username);
        userLoginDto.setPassword(DigestUtils.md5DigestAsHex(rawPassword.getBytes()));
        User user = userMapper.userLogin(userLoginDto);
        if (user == null) {
            throw new LoginErrorException(UserConstant.LOGIN_FAIL);
        }
        if (UserState.ILLEGAL.name().equals(user.getState())) {
            throw new LoginErrorException(UserConstant.USER_FROZEN);
        }
        String phone = user.getPhone();
        System.out.println(phone);
        String tokenKey = RedisCountConstant.userToken(phone);
        String cachedToken = stringRedisTemplate.opsForValue().get(tokenKey);
        UserLoginVo vo = new UserLoginVo();
        if (cachedToken != null && !cachedToken.isBlank()) {
            /* 复用旧 token，但必须续期，否则可能拿到一个即将过期的 token */
            stringRedisTemplate.expire(tokenKey, RedisCountConstant.TOKEN_TTL_HOURS, TimeUnit.HOURS);
            vo.setToken(cachedToken);
            vo.setRole(user.getRole());
            return vo;
        }
        String token = buildToken(user);
        stringRedisTemplate.opsForValue().set(tokenKey, token, RedisCountConstant.TOKEN_TTL_HOURS, TimeUnit.HOURS);
        vo.setToken(token);
        vo.setRole(user.getRole());
        ThreadLocalUtil.set(phone);
        return vo;
    }

    /* ==================== 忘记密码 ==================== */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String forgetPassword(ForgetPasswordDto forgetPasswordDto) {
        String phone = forgetPasswordDto.getPhone().trim();
        if (!PhoneNumberValidatorUtil.isValidPhoneNumber(phone)) {
            throw new PhoneErrorException(UserConstant.PHONE_ERROR);
        }
        User user = userMapper.selectByPhone(phone);
        if (user == null) {
            throw new PhoneErrorException(UserConstant.PHONE_NONEEXIST);
        }
        if (UserState.ILLEGAL.name().equals(user.getState())) {
            throw new StateErrorException(UserConstant.USER_STATE_ABNORMAL);
        }
        String newPwd = forgetPasswordDto.getNewPassword();
        String confirmPwd = forgetPasswordDto.getConfirmPassword();
        if (PasswordStrength.WEAK.equals(PasswordValidatorUtil.checkPasswordStrength(newPwd))) {
            throw new RegisterErrorException(UserConstant.PASSWORD_WEAK);
        }
        if (!Objects.equals(newPwd, confirmPwd)) {
            throw new PasswordErrorException(UserConstant.PASSWORD_CONFIRM_NOT_MATCH);
        }
        User update = new User();
        update.setPhone(phone);
        update.setPassword(DigestUtils.md5DigestAsHex(newPwd.getBytes()));
        update.setUpdateTime(LocalDateTime.now());
        userMapper.updateByPhone(update);
        clearTokens(phone);
        return UserConstant.UPDATE_OKAY;
    }

    /* ==================== 查询个人信息 ==================== */
    @Override
    public UserMessageVo selectByphone(String phone) {
        User user = userMapper.selectByPhone(phone);
        if (user == null) {
            throw new UserMessageException(UserConstant.UNKNOW_ERROR);
        }
        UserMessageVo vo = new UserMessageVo();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    /* ==================== 修改个人信息 ==================== */
    /* ==================== 修改个人信息 ==================== */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserMessageVo updateUser(UpdateUserDto updateUserDto) {
        String phone = ThreadLocalUtil.get();
        if (phone == null || phone.isBlank()) {
            throw new UserMessageException(UserConstant.UNKNOW_ERROR);
        }
        User user = userMapper.selectByPhone(phone);
        if (user == null) {
            throw new UserMessageException(UserConstant.ACCOUT_NOEXIST);
        }
        User update = new User();
        update.setPhone(phone);
        /* ---------- 1. 用户名 ---------- */
        String rawUsername = updateUserDto.getUsername();
        String newUsername = rawUsername == null ? null : rawUsername.trim();
        boolean usernameChanged = newUsername != null && !newUsername.isBlank() && !Objects.equals(user.getUsername(), newUsername);
        if (usernameChanged) {
            if (!UsernameUtil.isValid(newUsername)) {
                throw new RegisterErrorException(UserConstant.ACCOUT_ERROR);
            }
            if (userMapper.selectOtherByUsername(newUsername, phone) != null) {
                throw new RegisterErrorException(UserConstant.ACCOUT_REPEAT);
            }
            update.setUsername(newUsername);
        }
        /* ---------- 2. 头像：传了才校验、才更新 ---------- */
        String avatar = updateUserDto.getAvatar();
//        if (avatar != null && !avatar.isBlank()) {
//            try {
//                AvatarUtil.validate(avatar);
//            } catch (IllegalArgumentException e) {
//                throw new UserMessageException(e.getMessage());
//            }
//            update.setAvatar(avatar);
//        }
        update.setAvatar(avatar);
        /* ---------- 3. 密码 ---------- */
        boolean passwordChanged = false;
        String newPwd = updateUserDto.getNewPassword();
        if (newPwd != null && !newPwd.isBlank()) {
            if (!Objects.equals(newPwd, updateUserDto.getConfirmPassword())) {
                throw new PasswordErrorException(UserConstant.PASSWORD_CONFIRM_NOT_MATCH);
            }
            if (PasswordStrength.WEAK.equals(PasswordValidatorUtil.checkPasswordStrength(newPwd))) {
                throw new RegisterErrorException(UserConstant.PASSWORD_WEAK);
            }
            update.setPassword(DigestUtils.md5DigestAsHex(newPwd.getBytes()));
            passwordChanged = true;
        }

        /* ---------- 4. 落库 ---------- */
        try {
            userMapper.updateByPhone(update);
        } catch (DuplicateKeyException e) {
            throw new RegisterErrorException(UserConstant.ACCOUT_REPEAT);
        }

        if (passwordChanged) {
            afterCommit(() -> clearTokens(phone));
        }

        User latest = userMapper.selectByPhone(phone);
        if (latest == null) {
            throw new UserMessageException(UserConstant.ACCOUT_NOEXIST);
        }
        UserMessageVo vo = new UserMessageVo();
        BeanUtils.copyProperties(latest, vo);
        return vo;
    }

    /* ==================== 退出登录 ==================== */
    @Override
    public void userQuit(String phone) {
        stringRedisTemplate.delete(RedisCountConstant.userToken(phone));
    }

    /* ==================== 私有工具 ==================== */

    private String buildToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("phone", user.getPhone());
        claims.put("role", user.getRole());
        claims.put("username", user.getUsername());
        return JwtUtil.genToken(claims);
    }

    /** 密码变更后，清掉该用户的登录态 */
    private void clearTokens(String phone) {
        stringRedisTemplate.delete(RedisCountConstant.userToken(phone));
    }

    /** 有事务就等提交后再执行，没有就直接执行 */
    private void afterCommit(Runnable task) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    task.run();
                }
            });
        } else {
            task.run();
        }
    }
}