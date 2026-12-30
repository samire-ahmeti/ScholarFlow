package com.scholarflow.student;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface ProfileRepository extends JpaRepository<StudentProfile,Long> {
    Optional<StudentProfile> findByUserId(Long userId);

    @Query(value="select id from users where email=:email and enabled",nativeQuery=true)
    Long activeUser(@Param("email") String email);
}
