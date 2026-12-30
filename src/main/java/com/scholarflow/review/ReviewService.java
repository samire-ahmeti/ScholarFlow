package com.scholarflow.review;

import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {
    private final ReviewRepository repo;
    public ReviewService(ReviewRepository repo) { this.repo = repo; }

    public List<Map<String,Object>> pending() { return repo.pending(); }
    public List<Map<String,Object>> members() { return repo.members(); }
    public List<Map<String,Object>> assigned(String email) { return repo.assigned(email); }
    public List<Map<String,Object>> criteria(String email) { return repo.criteria(email); }

    public boolean assign(long application,long member) { return repo.assign(application,member); }

    @Transactional
    public boolean score(long id,String email,Map<String,String> form) {
        String note = form.getOrDefault("comments","").strip();
        if (note.length()>1000) return false;
        var limits = repo.limits(id,email);
        if (limits.isEmpty()) return false;
        Map<Long,BigDecimal> values = new LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (var entry : limits.entrySet()) {
            String raw = form.getOrDefault("points_"+entry.getKey(),"");
            if (!raw.matches("[0-9]{1,6}([.][0-9]{1,2})?")) return false;
            var points = new BigDecimal(raw);
            if (points.compareTo(entry.getValue())>0) return false;
            values.put(entry.getKey(),points);
            total = total.add(points);
        }
        repo.complete(id,values,total,note);
        return true;
    }
}
