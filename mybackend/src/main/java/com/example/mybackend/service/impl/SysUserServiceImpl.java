package com.example.mybackend.service.impl;

import com.example.mybackend.common.ResultCode;
import com.example.mybackend.controller.AuthController.LoginRequest;
import com.example.mybackend.controller.AuthController.LoginResponse;
import com.example.mybackend.controller.AuthController.RegisterRequest;
import com.example.mybackend.entity.SysUser;
import com.example.mybackend.exception.BusinessException;
import com.example.mybackend.mapper.SysUserMapper;
import com.example.mybackend.service.SysUserService;
import com.example.mybackend.util.JwtUtil;
import com.example.mybackend.util.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SysUserServiceImpl implements SysUserService {

    private final SysUserMapper sysUserMapper;
    private final JwtUtil jwtUtil;

    public SysUserServiceImpl(SysUserMapper sysUserMapper, JwtUtil jwtUtil) {
        this.sysUserMapper = sysUserMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        log.info("Service: 正在查询用户 username={}", request.username());
        SysUser user = sysUserMapper.selectByUsername(request.username());
        
        if (user == null) {
            log.warn("Service: 用户不存在 username={}", request.username());
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "用户名不存在");
        }
        
        log.info("Service: 找到用户 id={}, username={}, passwordHash={}", 
                 user.getId(), user.getUsername(), user.getPassword());
        
        // 调试用：显示前端传来的密码加密后是什么
        String encryptedInput = PasswordUtil.encrypt(request.password());
        log.info("Service: 输入密码加密后={}", encryptedInput);
        log.info("Service: 数据库密码={}", user.getPassword());
        
        if (!PasswordUtil.matches(request.password(), user.getPassword())) {
            log.warn("Service: 密码错误");
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "密码错误");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        log.info("Service: 生成Token成功");
        return new LoginResponse(token, user);
    }

    @Override
    public void register(RegisterRequest request) {
        log.info("Service: 正在注册用户 username={}", request.username());
        long count = sysUserMapper.countByUsername(request.username());
        if (count > 0) {
            log.warn("Service: 用户名已存在 username={}", request.username());
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "用户名已存在");
        }
        
        SysUser user = new SysUser();
        user.setUsername(request.username());
        user.setRealName(request.realName());
        String encryptedPwd = PasswordUtil.encrypt(request.password());
        log.info("Service: 注册密码加密后={}", encryptedPwd);
        user.setPassword(encryptedPwd);
        user.setPhone(request.phone());
        user.setRole(0);
        sysUserMapper.insert(user);
        log.info("Service: 注册成功 userId={}", user.getId());
    }
}
