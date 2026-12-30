package com.scholarflow.results;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ResultController {
    private final ResultService service;
    public ResultController(ResultService service) { this.service=service; }

    @GetMapping("/student/results")
    String results(Principal user,Model model) {
        model.addAttribute("results",service.mine(user.getName()));
        return "my-results";
    }
}
