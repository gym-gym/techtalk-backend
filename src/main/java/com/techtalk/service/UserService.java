package com.techtalk.service;

import com.techtalk.common.Result;
import com.techtalk.dto.LoginDTO;
import com.techtalk.dto.RegisterDTO;
import com.techtalk.vo.LoginVO;
import com.techtalk.vo.UserVO;

public interface UserService {

    /** 用户注册 */
    Result<Void> register(RegisterDTO dto);

    /** 用户登录 */
    Result<LoginVO> login(LoginDTO dto);

    /** 刷新 access_token */
    Result<LoginVO> refreshToken(String refreshToken);

    /** 根据ID获取用户信息 */
    UserVO getUserById(Long userId);
}
