package com.company.crm.config;

import com.company.crm.entity.Department;
import com.company.crm.entity.Employee;
import com.company.crm.enums.Position;
import com.company.crm.enums.Role;
import com.company.crm.repository.DepartmentRepository;
import com.company.crm.repository.EmployeeRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedDirector() {
        return args -> {
            if (employeeRepository.count() > 0) {
                return;
            }

            Department department = departmentRepository.findByName("Management")
                    .orElseGet(() -> departmentRepository.save(new Department(null, "Management", "Company leadership")));

            Employee director = new Employee();
            director.setFirstName("System");
            director.setLastName("Director");
            director.setMiddleName("Admin");
            director.setAge(35);
            director.setPassportSeries("AA");
            director.setPassportNumber("1234567");
            director.setPinfl("10000000000001");
            director.setNationality("Uzbek");
            director.setSalary(BigDecimal.ZERO);
            director.setAddress("Head office");
            director.setDepartment(department);
            director.setPosition(Position.DIRECTOR);
            director.setRole(Role.DIRECTOR);
            director.setPassword(passwordEncoder.encode("admin123"));
            employeeRepository.save(director);
        };
    }
}
