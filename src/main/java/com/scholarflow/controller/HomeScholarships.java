package com.scholarflow.controller;

import com.scholarflow.entity.Scholarship;
import com.scholarflow.service.ScholarshipService;
import java.util.List;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(assignableTypes = HomeController.class)
public class HomeScholarships {
    private final ScholarshipService service;

    public HomeScholarships(ScholarshipService service) {
        this.service = service;
    }

    @ModelAttribute("scholarships")
    public List<Scholarship> scholarships() {
        return service.openScholarships();
    }
}
