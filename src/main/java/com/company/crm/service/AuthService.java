package com.company.crm.service;

import com.company.crm.dto.LoginRequest;
import com.company.crm.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}
