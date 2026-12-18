package com.campus.secondhand.service;

import com.campus.secondhand.dto.LoginRequest;
import com.campus.secondhand.dto.LoginResponse;
import com.campus.secondhand.dto.RegisterRequest;
import com.campus.secondhand.entity.User;

public interface UserService {
    void register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
    User info();
}
