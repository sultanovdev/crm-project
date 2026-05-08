package com.company.crm.repository;

import com.company.crm.entity.Employee;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByPinflAndArchivedFalse(String pinfl);

    Optional<Employee> findByIdAndArchivedFalse(Long id);

    boolean existsByPinfl(String pinfl);

    Page<Employee> findAllByArchivedFalse(Pageable pageable);

    @Query("select e.department.name, count(e) from Employee e where e.archived = false group by e.department.name")
    List<Object[]> countActiveEmployeesByDepartment();

    @Query("select e from Employee e where e.archived = false and e.age between :min and :max")
    Page<Employee> findActiveByAgeBetween(@Param("min") Integer min, @Param("max") Integer max, Pageable pageable);

    @Query("select coalesce(sum(e.salary), 0) from Employee e where e.archived = false")
    BigDecimal totalActiveSalary();

    @Query("select count(e) from Employee e where e.archived = false")
    long countActiveEmployees();
}
