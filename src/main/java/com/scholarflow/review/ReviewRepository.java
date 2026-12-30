package com.scholarflow.review;

import java.math.BigDecimal;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReviewRepository {
    private final JdbcTemplate db;
    public ReviewRepository(JdbcTemplate db) { this.db = db; }

    private static final String MEMBERS = """
        SELECT u.id,u.full_name,u.email FROM users u
        JOIN user_roles ur ON ur.user_id=u.id JOIN roles r ON r.id=ur.role_id
        WHERE u.enabled AND r.name='COMMITTEE'
        """;

    List<Map<String,Object>> members() {
        return db.queryForList(MEMBERS+" ORDER BY u.full_name");
    }

    List<Map<String,Object>> pending() {
        return db.queryForList("""
            SELECT a.id,s.title,u.full_name FROM applications a
            JOIN student_profiles p ON p.id=a.student_profile_id
            JOIN users u ON u.id=p.user_id JOIN scholarships s ON s.id=a.scholarship_id
            WHERE a.status='SUBMITTED' AND s.status='CLOSED'
            AND NOT EXISTS (SELECT 1 FROM evaluations e WHERE e.application_id=a.id)
            ORDER BY s.title,a.id
            """);
    }

    boolean assign(long application,long member) {
        return db.update("""
            INSERT INTO evaluations(application_id,evaluator_id)
            SELECT a.id,m.id FROM applications a JOIN scholarships s ON s.id=a.scholarship_id
            JOIN student_profiles p ON p.id=a.student_profile_id
            CROSS JOIN (
            """ + MEMBERS + """
            ) m
            WHERE a.id=? AND a.status='SUBMITTED' AND s.status='CLOSED'
              AND m.id=? AND m.id<>p.user_id
              AND EXISTS (SELECT 1 FROM criteria c WHERE c.scholarship_id=s.id)
            ON CONFLICT(application_id) DO NOTHING
            """,application,member)==1;
    }

    List<Map<String,Object>> assigned(String email) {
        return db.queryForList("""
            SELECT e.id,a.id AS application_id,s.title,p.average_grade,p.faculty,p.study_program,
                   e.status,e.total_score FROM evaluations e
            JOIN users u ON u.id=e.evaluator_id
            JOIN applications a ON a.id=e.application_id JOIN scholarships s ON s.id=a.scholarship_id
            JOIN student_profiles p ON p.id=a.student_profile_id
            WHERE u.email=? AND u.enabled ORDER BY e.status,e.id
            """,email);
    }

    List<Map<String,Object>> criteria(String email) {
        return db.queryForList("""
            SELECT c.id,c.name,c.max_points,e.id AS evaluation_id FROM evaluations e
            JOIN users u ON u.id=e.evaluator_id JOIN applications a ON a.id=e.application_id
            JOIN criteria c ON c.scholarship_id=a.scholarship_id
            WHERE u.email=? AND e.status='ASSIGNED' ORDER BY c.id
            """,email);
    }

    Map<Long,BigDecimal> limits(long evaluation,String email) {
        var limits = new LinkedHashMap<Long,BigDecimal>();
        db.query("""
            SELECT c.id,c.max_points FROM evaluations e JOIN users u ON u.id=e.evaluator_id
            JOIN applications a ON a.id=e.application_id JOIN scholarships s ON s.id=a.scholarship_id
            JOIN criteria c ON c.scholarship_id=s.id
            WHERE e.id=? AND e.status='ASSIGNED' AND u.email=? AND u.enabled
              AND s.status='CLOSED' AND a.status='SUBMITTED'
            ORDER BY c.id FOR UPDATE OF e
            """, rs -> { limits.put(rs.getLong(1),rs.getBigDecimal(2)); }, evaluation,email);
        return limits;
    }

    void complete(long id,Map<Long,BigDecimal> values,BigDecimal total,String note) {
        values.forEach((criterion,points) -> db.update(
            "INSERT INTO criterion_scores(evaluation_id,criterion_id,points) VALUES(?,?,?)",
            id,criterion,points));
        db.update("""
            UPDATE evaluations SET total_score=?,comments=?,status='COMPLETED',evaluated_at=now()
            WHERE id=?
            """,total,note,id);
        db.update("""
            UPDATE applications SET status='EVALUATED'
            WHERE id=(SELECT application_id FROM evaluations WHERE id=?)
            """,id);
    }
}
