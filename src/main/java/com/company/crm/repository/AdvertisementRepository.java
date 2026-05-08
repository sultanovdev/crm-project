package com.company.crm.repository;

import com.company.crm.entity.Advertisement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AdvertisementRepository extends JpaRepository<Advertisement, Long> {
    Optional<Advertisement> findById(Long id);

    Page<Advertisement> findAllBy(Pageable pageable);

    @Query("select a.adType, coalesce(sum(a.cost), 0) from Advertisement a group by a.adType")
    List<Object[]> costByType();

    @Query("select a.createdBy.id, a.createdBy.firstName, a.createdBy.lastName, coalesce(sum(a.cost), 0) " +
            "from Advertisement a group by a.createdBy.id, a.createdBy.firstName, a.createdBy.lastName order by sum(a.cost) desc")
    List<Object[]> topSpenders(Pageable pageable);

    long countByStartedAtGreaterThanEqual(LocalDateTime from);

    @Query("select count(a) from Advertisement a where a.startedAt >= :from and a.startedAt <= :to")
    long countStartedBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query(value = "select count(*) from advertisements a where (a.started_at + (a.duration_days * interval '1 day')) between :from and :to",
            nativeQuery = true)
    long countEndedBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("select a.adType, count(a) from Advertisement a group by a.adType")
    List<Object[]> countByType();
}
