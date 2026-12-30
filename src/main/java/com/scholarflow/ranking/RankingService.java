package com.scholarflow.ranking;

import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class RankingService {
    private final RankingRepository repository;
    public RankingService(RankingRepository repository) { this.repository=repository; }

    public List<Map<String,Object>> list() { return repository.competitions(); }

    public List<Map<String,Object>> ranking(long id) {
        return repository.rows(id);
    }

    static String readiness(long received, long graded, boolean tie) {
        if (received==0) return "Pa aplikime";
        if (received!=graded) return "Renditje paraprake · ka aplikime pa vlerësim";
        if (tie) return "Ka barazim pikësh në kufirin e kuotës";
        return "Vlerësimi ka përfunduar";
    }
}
