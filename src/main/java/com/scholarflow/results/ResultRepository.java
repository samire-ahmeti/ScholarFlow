package com.scholarflow.results;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ResultRepository {
    private final JdbcTemplate db;
    public ResultRepository(JdbcTemplate db) { this.db=db; }
    List<Map<String,Object>> publishedFor(String email) {
        return db.queryForList("""
            SELECT s.title,r.application_id,r.total_score,r.place_no,r.outcome,s.quota,
                   to_char(s.published_at AT TIME ZONE 'Europe/Belgrade','DD.MM.YYYY HH24:MI') AS published
            FROM scholarship_rankings r JOIN scholarships s ON s.id=r.scholarship_id
            JOIN student_profiles p ON p.id=r.student_profile_id JOIN users u ON u.id=p.user_id
            WHERE s.status='PUBLISHED' AND s.published_at IS NOT NULL AND u.enabled AND u.email=?
            ORDER BY s.published_at DESC,r.application_id
            """,email);
    }
}
