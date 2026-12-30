package com.scholarflow.student;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Locale;

@Entity
@Table(name="student_profiles")
public class StudentProfile {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="user_id", unique=true)
    private Long userId;
    @Column(name="student_number", unique=true)
    private String studentNumber;
    private String faculty;
    @Column(name="study_program")
    private String studyProgram;
    @Column(name="average_grade",precision=4,scale=2)
    private BigDecimal averageGrade;

    protected StudentProfile() {}
    StudentProfile(Long userId) { this.userId = userId; }
    void update(ProfileForm form) {
        studentNumber = form.studentNumber().strip().toUpperCase(Locale.ROOT);
        faculty = form.faculty().strip();
        studyProgram = form.studyProgram().strip();
        averageGrade = form.averageGrade();
    }
    public Long getId() { return id; }
    public String getStudentNumber() { return studentNumber; }
    public String getFaculty() { return faculty; }
    public String getStudyProgram() { return studyProgram; }
    public BigDecimal getAverageGrade() { return averageGrade; }
}
