package com.scholarflow.auth;

import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
    private final Accounts accounts;
    public AuthController(Accounts accounts) { this.accounts = accounts; }

    @GetMapping("/login")
    String login(Principal user) { return user == null ? "login" : "redirect:/panel"; }

    @GetMapping("/register")
    String registration(Principal user) { return user == null ? "register" : "redirect:/panel"; }

    @PostMapping("/register")
    String register(@Valid @ModelAttribute Registration form, BindingResult errors,
                    Principal user, Model model) {
        if (user != null) return "redirect:/panel";
        String message = "Regjistrimi dështoi. Kontrollo emailin ose provo të kyçesh.";
        if (errors.hasErrors()) message = "Kontrollo emrin, emailin dhe gjatësinë e fjalëkalimit.";
        else if (!form.password().equals(form.confirmation())) message = "Fjalëkalimet nuk përputhen.";
        else if (form.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            message = "Fjalëkalimi kalon 72 bajtë. Përdor më pak karaktere.";
        else {
            try {
                if (accounts.register(form)) return "redirect:/login?registered";
            } catch (DataIntegrityViolationException ex) {
                // Mund të jetë regjistruar i njëjti email nga një kërkesë tjetër.
            }
        }
        model.addAttribute("problem", message);
        model.addAttribute("nameValue", form.fullName());
        model.addAttribute("emailValue", form.email());
        return "register";
    }

    @GetMapping("/panel")
    String route(Authentication user) {
        var roles = user.getAuthorities().stream().map(a -> a.getAuthority()).toList();
        if (roles.contains("ROLE_ADMIN")) return "redirect:/admin/panel";
        if (roles.contains("ROLE_COMMITTEE")) return "redirect:/committee/panel";
        if (roles.contains("ROLE_STUDENT")) return "redirect:/student/panel";
        throw new org.springframework.security.access.AccessDeniedException("Pa rol");
    }

    @GetMapping("/student/panel")
    String student(Model model) {
        return "redirect:/student/profile";
    }

    @GetMapping("/admin/panel")
    String admin(Model model) {
        return "redirect:/admin/scholarships";
    }
    @GetMapping("/committee/panel")
    String committee(Model model) { return "redirect:/committee/reviews"; }
    private String panel(Model model, String role) {
        model.addAttribute("roleTitle", role);
        return "account";
    }
}
