package com.attendance.service;

import com.attendance.dto.LoginRequest;
import com.attendance.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}
