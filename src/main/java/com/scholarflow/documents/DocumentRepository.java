package com.scholarflow.documents;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DocumentRepository {
    private final JdbcTemplate db;
    public DocumentRepository(JdbcTemplate db) { this.db=db; }

    List<Map<String,Object>> applications(String email) {
        return db.queryForList("""
            SELECT a.id,s.title,(s.status='OPEN' AND s.start_date<=now() AND s.deadline>now()
            AND a.status='SUBMITTED') AS editable
            FROM applications a JOIN scholarships s ON s.id=a.scholarship_id
            JOIN student_profiles p ON p.id=a.student_profile_id JOIN users u ON u.id=p.user_id
            WHERE u.email=? AND u.enabled ORDER BY a.id DESC
            """,email);
    }

    private static final String OWNER = """
        JOIN student_profiles p ON p.id=a.student_profile_id JOIN users u ON u.id=p.user_id
        """;
    private static final String MEMBER = """
        JOIN evaluations e ON e.application_id=a.id JOIN users u ON u.id=e.evaluator_id
        """;

    List<Map<String,Object>> list(String email, Long application) {
        String query = """
            SELECT d.id,d.application_id,d.original_name,octet_length(d.content) AS bytes
            FROM documents d JOIN applications a ON a.id=d.application_id
            """;
        if (application==null) {
            return db.queryForList(query+OWNER+" WHERE u.email=? AND u.enabled ORDER BY d.id",email);
        }
        return db.queryForList(query+MEMBER+" WHERE u.email=? AND u.enabled AND a.id=? ORDER BY d.id",
            email,application);
    }

    Optional<byte[]> read(long id,String email,boolean committee) {
        String query = "SELECT d.content FROM documents d JOIN applications a ON a.id=d.application_id "
            +(committee ? MEMBER : OWNER)+" WHERE u.email=? AND u.enabled AND d.id=?";
        return db.query(query,(rs,i)->rs.getBytes(1),email,id).stream().findFirst();
    }

    boolean lock(long application,String email) {
        return !db.queryForList("""
            SELECT a.id FROM applications a JOIN scholarships s ON s.id=a.scholarship_id
            JOIN student_profiles p ON p.id=a.student_profile_id JOIN users u ON u.id=p.user_id
            WHERE u.email=? AND u.enabled AND a.id=? AND a.status='SUBMITTED'
            AND s.status='OPEN' AND s.start_date<=now() AND s.deadline>now()
            FOR UPDATE OF a FOR SHARE OF s
            """,email,application).isEmpty();
    }

    boolean store(long application,String name,byte[] data) {
        return db.update("""
            INSERT INTO documents(application_id,original_name,storage_key,content_type,content)
            SELECT ?,?,?,'application/pdf',? WHERE
            (SELECT count(*) FROM documents WHERE application_id=?) < 5
            ON CONFLICT(application_id,original_name) DO NOTHING
            """,application,name,UUID.randomUUID(),data,application)==1;
    }

    boolean remove(long application,long id) {
        return db.update("DELETE FROM documents WHERE id=? AND application_id=?",id,application)==1;
    }
}
