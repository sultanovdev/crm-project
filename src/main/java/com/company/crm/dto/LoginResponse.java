package com.company.crm.dto;

import com.company.crm.enums.Role;

public record LoginResponse(String token, String tokenType, Long employeeId, String username, Role role) {
}
