package com.scholarflow.publication;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PublicationRepository {
    private final JdbcTemplate db;
    public PublicationRepository(JdbcTemplate db) { this.db=db; }

    boolean publish(long id) {
        return db.update("""
            UPDATE scholarships s SET status='PUBLISHED',published_at=current_timestamp
            WHERE s.id=? AND s.status='CLOSED' AND s.published_at IS NULL
              AND EXISTS (SELECT 1 FROM applications a WHERE a.scholarship_id=s.id)
              AND NOT EXISTS (
                  SELECT 1 FROM applications a
                  LEFT JOIN scholarship_rankings r ON r.application_id=a.id
                  WHERE a.scholarship_id=s.id AND (r.application_id IS NULL OR r.outcome='TIE')
              )
            """,id)==1;
    }
}
