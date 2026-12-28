package com.scholarflow.admin;

import java.util.*;
import java.math.BigDecimal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class OfferRepository {
    private final JdbcTemplate db;
    public OfferRepository(JdbcTemplate db) { this.db = db; }

    List<Map<String,Object>> list() {
        return db.queryForList("""
            SELECT id,title,category,description,amount,quota,status,
                to_char(start_date AT TIME ZONE 'Europe/Belgrade','YYYY-MM-DD"T"HH24:MI') AS begins,
                to_char(deadline AT TIME ZONE 'Europe/Belgrade','YYYY-MM-DD"T"HH24:MI') AS ends,
                to_char(deadline AT TIME ZONE 'Europe/Belgrade','DD.MM.YYYY HH24:MI') AS closes
            FROM scholarships ORDER BY id DESC
            """);
    }
    List<Map<String,Object>> criteria() {
        return db.queryForList("SELECT id,scholarship_id,name,max_points FROM criteria ORDER BY id");
    }
    int save(OfferForm f, String email) {
        var start = f.start().atZone(OfferForm.ZONE).toOffsetDateTime();
        var end = f.deadline().atZone(OfferForm.ZONE).toOffsetDateTime();
        if (f.id() == null) {
            return db.update("""
                INSERT INTO scholarships(title,category,description,amount,quota,start_date,deadline,created_by)
                SELECT ?,?,?,?,?,?,?,id FROM users WHERE email=? AND enabled
                """, f.title().strip(),f.category().strip(),f.description().strip(),
                f.amount(),f.quota(),start,end,email);
        }
        return db.update("""
            UPDATE scholarships SET title=?,category=?,description=?,amount=?,quota=?,start_date=?,deadline=?
            WHERE id=? AND status='DRAFT'
            """, f.title().strip(),f.category().strip(),f.description().strip(),
            f.amount(),f.quota(),start,end,f.id());
    }
    boolean lockDraft(long id) {
        return !db.queryForList("SELECT id FROM scholarships WHERE id=? AND status='DRAFT' FOR UPDATE",id).isEmpty();
    }
    int add(long id, String name, BigDecimal points) {
        return db.update("""
            INSERT INTO criteria(scholarship_id,name,max_points) VALUES (?,?,?)
            ON CONFLICT (scholarship_id,name) DO NOTHING
            """,id,name,points);
    }
    int remove(long id, long criterion) {
        return db.update("DELETE FROM criteria WHERE scholarship_id=? AND id=?",id,criterion);
    }
    int delete(long id) {
        db.update("DELETE FROM criteria WHERE scholarship_id=?",id);
        return db.update("DELETE FROM scholarships WHERE id=? AND status='DRAFT'",id);
    }
    int open(long id) {
        return db.update("""
            UPDATE scholarships SET status='OPEN' WHERE id=? AND status='DRAFT'
            AND deadline>current_timestamp AND EXISTS
            (SELECT 1 FROM criteria WHERE scholarship_id=scholarships.id)
            """,id);
    }
    int close(long id) {
        return db.update("UPDATE scholarships SET status='CLOSED' WHERE id=? AND status='OPEN'",id);
    }
}
