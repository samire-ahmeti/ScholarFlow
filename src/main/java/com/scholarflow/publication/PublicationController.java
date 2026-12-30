package com.scholarflow.publication;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PublicationController {
    private final PublicationService service;
    public PublicationController(PublicationService service) { this.service=service; }

    @PostMapping("/admin/publication")
    String publish(@RequestParam("id") long id,RedirectAttributes flash) {
        boolean done=service.publish(id);
        flash.addFlashAttribute("notice",done ? "Rezultatet u publikuan." :
            "Publikimi nuk u krye. Kontrollo statusin, vlerësimet dhe kuotën.");
        flash.addAttribute("id",id);
        return "redirect:/admin/rankings";
    }
}
