package com.example.studyhelper.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.studyhelper.common.BusinessException;
import com.example.studyhelper.common.ResultCode;
import com.example.studyhelper.dto.user.LoginDTO;
import com.example.studyhelper.dto.user.RegisterDTO;
import com.example.studyhelper.entity.User;
import com.example.studyhelper.mapper.UserMapper;
import com.example.studyhelper.service.UserService;
import com.example.studyhelper.utils.JwtUtil;
import com.example.studyhelper.utils.UserConverter;
import com.example.studyhelper.vo.user.LoginVO;
import com.example.studyhelper.vo.user.UserInfoVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserMapper userMapper, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoVO register(RegisterDTO dto) {
        Optional.ofNullable(userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())))
                .ifPresent(u -> { throw new BusinessException(ResultCode.BAD_REQUEST, "用户名已存在"); });

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() == null || dto.getNickname().trim().isEmpty() ? dto.getUsername() : dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setRole("user");
        userMapper.insert(user);
        log.info("新用户注册: id={}, username={}", user.getId(), user.getUsername());
        return UserConverter.toUserInfoVO(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            log.warn("登录失败: username={}", dto.getUsername());
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
        log.info("用户登录: id={}, username={}", user.getId(), user.getUsername());
        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.generateToken(user.getId()));
        vo.setUserInfo(UserConverter.toUserInfoVO(user));
        return vo;
    }

    @Override
    public UserInfoVO getCurrentUserInfo(Long userId) {
        return Optional.ofNullable(userMapper.selectById(userId))
                .map(UserConverter::toUserInfoVO)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "用户不存在"));
    }
}