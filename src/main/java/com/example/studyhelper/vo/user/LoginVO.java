package com.example.studyhelper.vo.user;

import lombok.Data;

@Data
public class LoginVO {

    private String token;
    private UserInfoVO userInfo;
}
