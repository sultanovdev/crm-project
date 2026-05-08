package com.company.crm.repository;

import com.company.crm.entity.Customer;
import com.company.crm.entity.Employee;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByIdAndArchivedFalse(Long id);

    boolean existsByPinfl(String pinfl);

    Page<Customer> findAllByArchivedFalse(Pageable pageable);

    Page<Customer> findAllByRegisteredByAndArchivedFalse(Employee registeredBy, Pageable pageable);

    long countByRegisteredAtBetweenAndArchivedFalse(LocalDateTime from, LocalDateTime to);

    @Query("select c.registeredBy.id, c.registeredBy.firstName, c.registeredBy.lastName, count(c) " +
            "from Customer c where c.archived = false group by c.registeredBy.id, c.registeredBy.firstName, c.registeredBy.lastName " +
            "order by count(c) desc")
    List<Object[]> topRegistrars(Pageable pageable);

    @Query("select cast(c.registeredAt as localdate), count(c) from Customer c " +
            "where c.archived = false and c.registeredAt >= :from group by cast(c.registeredAt as localdate) order by count(c) desc")
    List<Object[]> busiestDaysSince(@Param("from") LocalDateTime from, Pageable pageable);
}
