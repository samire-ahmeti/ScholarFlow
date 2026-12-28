package com.scholarflow.student;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="applications")
public class StudentApplication {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="student_profile_id")
    private Long studentProfileId;
    @Column(name="scholarship_id")
    private Long scholarshipId;
    @Column(name="submitted_at")
    private Instant submittedAt;
    private String status;

    protected StudentApplication() {}
    public Long getId() { return id; }
    public Long getScholarshipId() { return scholarshipId; }
    public Instant getSubmittedAt() { return submittedAt; }
    public String getStatus() { return status; }
}
