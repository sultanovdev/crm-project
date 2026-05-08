package com.company.crm.mapper;

import com.company.crm.dto.EmployeeRequest;
import com.company.crm.dto.EmployeeResponse;
import com.company.crm.entity.Department;
import com.company.crm.entity.Employee;
import com.company.crm.enums.Position;
import com.company.crm.enums.Role;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-08T10:35:51+0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Oracle Corporation)"
)
@Component
public class EmployeeMapperImpl implements EmployeeMapper {

    @Override
    public Employee toEntity(EmployeeRequest request) {
        if ( request == null ) {
            return null;
        }

        Employee employee = new Employee();

        employee.setFirstName( request.firstName() );
        employee.setLastName( request.lastName() );
        employee.setMiddleName( request.middleName() );
        employee.setAge( request.age() );
        employee.setPassportSeries( request.passportSeries() );
        employee.setPassportNumber( request.passportNumber() );
        employee.setPinfl( request.pinfl() );
        employee.setNationality( request.nationality() );
        employee.setSalary( request.salary() );
        employee.setAddress( request.address() );
        employee.setPosition( request.position() );
        employee.setRole( request.role() );
        employee.setPassword( request.password() );

        return employee;
    }

    @Override
    public EmployeeResponse toResponse(Employee employee) {
        if ( employee == null ) {
            return null;
        }

        Long departmentId = null;
        String departmentName = null;
        Long id = null;
        String firstName = null;
        String lastName = null;
        String middleName = null;
        Integer age = null;
        String passportSeries = null;
        String passportNumber = null;
        String pinfl = null;
        String nationality = null;
        BigDecimal salary = null;
        String address = null;
        Position position = null;
        Role role = null;
        Boolean archived = null;
        LocalDateTime createdAt = null;

        departmentId = employeeDepartmentId( employee );
        departmentName = employeeDepartmentName( employee );
        id = employee.getId();
        firstName = employee.getFirstName();
        lastName = employee.getLastName();
        middleName = employee.getMiddleName();
        age = employee.getAge();
        passportSeries = employee.getPassportSeries();
        passportNumber = employee.getPassportNumber();
        pinfl = employee.getPinfl();
        nationality = employee.getNationality();
        salary = employee.getSalary();
        address = employee.getAddress();
        position = employee.getPosition();
        role = employee.getRole();
        archived = employee.getArchived();
        createdAt = employee.getCreatedAt();

        EmployeeResponse employeeResponse = new EmployeeResponse( id, firstName, lastName, middleName, age, passportSeries, passportNumber, pinfl, nationality, salary, address, departmentId, departmentName, position, role, archived, createdAt );

        return employeeResponse;
    }

    @Override
    public void updateEntity(EmployeeRequest request, Employee employee) {
        if ( request == null ) {
            return;
        }

        employee.setFirstName( request.firstName() );
        employee.setLastName( request.lastName() );
        employee.setMiddleName( request.middleName() );
        employee.setAge( request.age() );
        employee.setPassportSeries( request.passportSeries() );
        employee.setPassportNumber( request.passportNumber() );
        employee.setPinfl( request.pinfl() );
        employee.setNationality( request.nationality() );
        employee.setSalary( request.salary() );
        employee.setAddress( request.address() );
        employee.setPosition( request.position() );
        employee.setRole( request.role() );
    }

    private Long employeeDepartmentId(Employee employee) {
        if ( employee == null ) {
            return null;
        }
        Department department = employee.getDepartment();
        if ( department == null ) {
            return null;
        }
        Long id = department.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String employeeDepartmentName(Employee employee) {
        if ( employee == null ) {
            return null;
        }
        Department department = employee.getDepartment();
        if ( department == null ) {
            return null;
        }
        String name = department.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }
}
