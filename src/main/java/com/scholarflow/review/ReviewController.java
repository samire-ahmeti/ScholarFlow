package com.scholarflow.review;

import java.security.Principal;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReviewController {
    private final ReviewService reviews;
    public ReviewController(ReviewService reviews) { this.reviews = reviews; }

    @GetMapping("/admin/assignments")
    String assignments(Model model) {
        model.addAttribute("pending",reviews.pending());
        model.addAttribute("members",reviews.members());
        return "assignments";
    }

    @PostMapping("/admin/assignments")
    String assign(@RequestParam("application") long application,@RequestParam("member") long member,
                  RedirectAttributes flash) {
        boolean ok = reviews.assign(application,member);
        flash.addFlashAttribute("notice",ok ? "Shqyrtuesi u caktua." : "Kontrollo konkursin dhe shqyrtuesin.");
        return "redirect:/admin/assignments";
    }

    @GetMapping("/committee/reviews")
    String list(Principal user, Model model) {
        model.addAttribute("reviews",reviews.assigned(user.getName()));
        model.addAttribute("criteria",reviews.criteria(user.getName()));
        return "reviews";
    }

    @PostMapping("/committee/reviews")
    String score(@RequestParam("id") long id, @RequestParam Map<String,String> form,
                 Principal user, RedirectAttributes flash) {
        boolean ok = reviews.score(id,user.getName(),form);
        flash.addFlashAttribute("notice",ok ? "Vlerësimi u ruajt." :
            "Kontrollo pikët dhe nëse aplikimi është ende në pritje.");
        return "redirect:/committee/reviews";
    }
}
