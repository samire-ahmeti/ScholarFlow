package com.scholarflow.service;

import com.scholarflow.entity.Scholarship;
import com.scholarflow.repository.ScholarshipRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ScholarshipService {
    private final ScholarshipRepository repository;

    public ScholarshipService(ScholarshipRepository repository) {
        this.repository = repository;
    }

    public List<Scholarship> openScholarships() {
        return repository.findOpenAt(Instant.now());
    }
}
