package com.scholarflow.student;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<StudentApplication,Long> {
    interface Summary {
        Long getScholarshipId();
        String getTitle();
        String getStatus();
    }

    @Query(value="""
        SELECT s.id AS "scholarshipId", s.title, a.status
        FROM applications a JOIN scholarships s ON a.scholarship_id=s.id
        WHERE a.student_profile_id=:profile ORDER BY a.submitted_at DESC
        """,nativeQuery=true)
    List<Summary> history(@Param("profile") Long profile);

    @Modifying
    @Query(value="""
        INSERT INTO applications(student_profile_id,scholarship_id)
        SELECT :profile,s.id FROM scholarships s
        WHERE s.id=:scholarship AND s.status='OPEN'
          AND s.start_date<=current_timestamp AND s.deadline>current_timestamp
        ON CONFLICT (student_profile_id,scholarship_id) DO NOTHING
        """,nativeQuery=true)
    int submit(@Param("profile") Long profile, @Param("scholarship") Long scholarship);
}
