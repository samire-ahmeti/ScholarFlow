package com.scholarflow.service;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class ScholarshipServiceTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired ScholarshipService service;

    @Test
    void onlyCurrentlyOpenScholarshipsAppear() {
        String key = UUID.randomUUID().toString();
        Long owner = jdbc.queryForObject("""
            insert into users(full_name, email, password_hash, enabled)
            values ('Test', ?, 'disabled', false) returning id
            """, Long.class, key + "@example.invalid");
        jdbc.update("""
            insert into scholarships(created_by,title,description,category,amount,quota,start_date,deadline,status)
            select ?, ? || v.label, 'Test','Test',100,1,
                   now() + v.a * interval '1 day', now() + v.b * interval '1 day',v.state
            from (values ('active',-1,1,'OPEN'),('future',1,2,'OPEN'),
                         ('past',-2,-1,'OPEN'),('draft',-1,1,'DRAFT'),
                         ('closed',-1,1,'CLOSED')) as v(label,a,b,state)
            """, owner, key);
        var titles = service.openScholarships().stream().map(s -> s.getTitle())
                .filter(title -> title.startsWith(key)).toList();
        assertEquals(java.util.List.of(key + "active"), titles);
    }
}
