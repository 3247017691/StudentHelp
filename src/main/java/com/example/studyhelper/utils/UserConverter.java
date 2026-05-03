package com.example.studyhelper.utils;

import com.example.studyhelper.entity.User;
import com.example.studyhelper.vo.user.UserInfoVO;

import java.util.Optional;

public final class UserConverter {

    private UserConverter() {}

    public static UserInfoVO toUserInfoVO(User user) {
        return Optional.ofNullable(user)
                .map(u -> {
                    UserInfoVO vo = new UserInfoVO();
                    vo.setUserId(u.getId());
                    vo.setUsername(u.getUsername());
                    vo.setNickname(u.getNickname());
                    vo.setEmail(u.getEmail());
                    vo.setAvatar(u.getAvatar());
                    vo.setRole(u.getRole());
                    return vo;
                })
                .orElse(null);
    }
}
