package com.scholarflow.student;

import com.scholarflow.service.ScholarshipService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student/profile")
public class StudentController {
    private final StudentService students;
    private final ScholarshipService scholarships;

    public StudentController(StudentService students, ScholarshipService scholarships) {
        this.students = students;
        this.scholarships = scholarships;
    }

    @GetMapping
    String page(Principal user, Model model) {
        var profile = students.profile(user.getName());
        var history = students.history(profile);
        model.addAttribute("profile", profile);
        model.addAttribute("history", history);
        model.addAttribute("applied", history.stream().map(ApplicationRepository.Summary::getScholarshipId).toList());
        var offers = scholarships.openScholarships();
        var formatter = java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(java.time.ZoneId.of("Europe/Belgrade"));
        var dates = new java.util.HashMap<Long,String>();
        for (var offer : offers) dates.put(offer.getId(),formatter.format(offer.getDeadline()));
        model.addAttribute("dates", dates);
        model.addAttribute("offers", offers);
        return "student-profile";
    }

    @PostMapping
    String save(@Valid @ModelAttribute ProfileForm form, BindingResult errors,
                Principal user, RedirectAttributes flash) {
        String message = "Kontrollo të dhënat. Mesatarja duhet të jetë nga 6 deri në 10.";
        if (!errors.hasErrors()) {
            try {
                students.save(user.getName(), form);
                message = "Profili u ruajt.";
            } catch (DataIntegrityViolationException ex) {
                message = "Profili nuk u ruajt. Kontrollo nëse numri i studentit është në përdorim.";
            }
        }
        flash.addFlashAttribute("notice", message);
        return "redirect:/student/profile";
    }

    @PostMapping("/apply")
    String apply(@RequestParam("id") long id, Principal user, RedirectAttributes flash) {
        boolean ok = students.apply(user.getName(), id);
        flash.addFlashAttribute("notice", ok ? "Aplikimi u dorëzua." :
            "Kontrollo profilin dhe afatin. Lejohet vetëm një aplikim për bursë.");
        return "redirect:/student/profile";
    }
}
