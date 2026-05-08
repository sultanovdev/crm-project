package com.company.crm.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.company.crm.entity.Employee;
import com.company.crm.enums.Position;
import com.company.crm.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {
    private static final String SECRET = "company-crm-demo-secret-key-company-crm-demo-secret-key";

    private EmployeePrincipal principal;

    @BeforeEach
    void setUp() {
        principal = new EmployeePrincipal(employee("12345678901234"));
    }

    @Test
    void generateToken_validUser_returnsNonNullNonEmptyString() {
        JwtService jwtService = new JwtService(SECRET, 60_000);

        String token = jwtService.generateToken(principal);

        assertThat(token).isNotBlank();
    }

    @Test
    void extractUsername_validToken_returnsCorrectUsername() {
        JwtService jwtService = new JwtService(SECRET, 60_000);
        String token = jwtService.generateToken(principal);

        String username = jwtService.extractUsername(token);

        assertThat(username).isEqualTo("12345678901234");
    }

    @Test
    void isValid_unexpiredToken_returnsTrue() {
        JwtService jwtService = new JwtService(SECRET, 60_000);
        String token = jwtService.generateToken(principal);

        boolean result = jwtService.isValid(token, principal);

        assertThat(result).isTrue();
    }

    @Test
    void isValid_expiredToken_returnsFalse() {
        JwtService jwtService = new JwtService(SECRET, -1);
        String token = jwtService.generateToken(principal);

        boolean result = jwtService.isValid(token, principal);

        assertThat(result).isFalse();
    }

    @Test
    void isValid_tamperedToken_returnsFalse() {
        JwtService jwtService = new JwtService(SECRET, 60_000);
        String token = jwtService.generateToken(principal);
        String tampered = token.substring(0, token.length() - 2) + "xx";

        boolean result = jwtService.isValid(tampered, principal);

        assertThat(result).isFalse();
    }

    private Employee employee(String pinfl) {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setFirstName("Ali");
        employee.setLastName("Valiyev");
        employee.setPinfl(pinfl);
        employee.setPosition(Position.EMPLOYEE);
        employee.setRole(Role.DIRECTOR);
        employee.setPassword("encoded");
        employee.setArchived(false);
        return employee;
    }
}
