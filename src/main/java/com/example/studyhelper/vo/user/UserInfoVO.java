package com.example.studyhelper.vo.user;

import lombok.Data;

@Data
public class UserInfoVO {

    private Long userId;
    private String username;
    private String nickname;
    private String email;
    private String avatar;
    private String role;
}
