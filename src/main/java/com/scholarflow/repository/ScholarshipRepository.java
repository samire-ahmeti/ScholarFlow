package com.scholarflow.repository;

import com.scholarflow.entity.Scholarship;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ScholarshipRepository extends JpaRepository<Scholarship, Long> {
    @Query("""
        select s from Scholarship s
        where s.status = 'OPEN' and s.startDate <= :now and s.deadline > :now
        order by s.deadline, s.id
        """)
    List<Scholarship> findOpenAt(@Param("now") Instant now);
}
