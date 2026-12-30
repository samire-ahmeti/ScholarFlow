package com.scholarflow.results;

import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class ResultService {
    private final ResultRepository repository;
    public ResultService(ResultRepository repository) { this.repository=repository; }
    public List<Map<String,Object>> mine(String email) { return repository.publishedFor(email); }
}
