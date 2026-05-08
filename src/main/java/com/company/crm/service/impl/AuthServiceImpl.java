package com.company.crm.service.impl;

import com.company.crm.dto.LoginRequest;
import com.company.crm.dto.LoginResponse;
import com.company.crm.security.EmployeePrincipal;
import com.company.crm.security.JwtService;
import com.company.crm.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    public LoginResponse login(LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        EmployeePrincipal principal = (EmployeePrincipal) authentication.getPrincipal();
        return new LoginResponse(
                jwtService.generateToken(principal),
                "Bearer",
                principal.getId(),
                principal.getUsername(),
                principal.getRole());
    }
}
