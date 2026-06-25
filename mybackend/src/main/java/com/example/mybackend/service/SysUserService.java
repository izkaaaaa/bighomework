package com.example.mybackend.service;

import com.example.mybackend.controller.AuthController.LoginRequest;
import com.example.mybackend.controller.AuthController.LoginResponse;
import com.example.mybackend.controller.AuthController.RegisterRequest;

public interface SysUserService {

    LoginResponse login(LoginRequest request);

    void register(RegisterRequest request);
}
