package com.scholarflow.ranking;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RankingRepository {
    private final JdbcTemplate db;
    public RankingRepository(JdbcTemplate db) { this.db = db; }

    List<Map<String,Object>> competitions() {
        return db.queryForList("""
            SELECT s.id,s.title,s.quota,s.status,count(a.id) AS received,
                   count(r.application_id) AS graded
            FROM scholarships s LEFT JOIN applications a ON a.scholarship_id=s.id
            LEFT JOIN scholarship_rankings r ON r.application_id=a.id
            WHERE s.status IN ('CLOSED','PUBLISHED')
            GROUP BY s.id,s.title,s.quota,s.status ORDER BY s.id DESC
            """);
    }

    List<Map<String,Object>> rows(long scholarship) {
        return db.queryForList("""
            SELECT r.application_id,r.place_no,r.total_score,r.outcome,u.full_name
            FROM scholarship_rankings r JOIN scholarships s ON s.id=r.scholarship_id
            JOIN student_profiles p ON p.id=r.student_profile_id
            JOIN users u ON u.id=p.user_id
            WHERE s.id=? AND s.status IN ('CLOSED','PUBLISHED')
            ORDER BY r.place_no,r.application_id
            """,scholarship);
    }
}
