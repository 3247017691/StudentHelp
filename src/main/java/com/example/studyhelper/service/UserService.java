package com.example.studyhelper.service;

import com.example.studyhelper.dto.user.LoginDTO;
import com.example.studyhelper.dto.user.RegisterDTO;
import com.example.studyhelper.vo.user.LoginVO;
import com.example.studyhelper.vo.user.UserInfoVO;

public interface UserService {

    UserInfoVO register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);

    UserInfoVO getCurrentUserInfo(Long userId);
}
