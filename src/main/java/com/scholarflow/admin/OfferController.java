package com.scholarflow.admin;

import java.security.Principal;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/scholarships")
public class OfferController {
    private final OfferService service;
    public OfferController(OfferService service) { this.service = service; }

    @GetMapping
    String page(@RequestParam(value="edit",required=false) Long edit, Model model) {
        var offers = service.list();
        model.addAttribute("offers",offers);
        model.addAttribute("criteria",service.criteria());
        model.addAttribute("draft",offers.stream().filter(s -> "DRAFT".equals(s.get("status"))
            && s.get("id").equals(edit)).findFirst().orElse(null));
        return "admin-offers";
    }

    @PostMapping
    String save(@Valid @ModelAttribute OfferForm form, BindingResult errors,
                Principal user, RedirectAttributes flash) {
        boolean ok = !errors.hasErrors() && service.save(form,user.getName());
        flash.addFlashAttribute("notice", ok ? "Drafti u ruajt. Shto kriteret para hapjes." :
            "Ruajtja dështoi. Kontrollo fushat, afatin dhe statusin e bursës.");
        return "redirect:/admin/scholarships";
    }

    @PostMapping("/change")
    String change(@RequestParam("id") long id, @RequestParam("action") String action,
                  @RequestParam(value="criterion",required=false) Long criterion,
                  @RequestParam(value="name",required=false) String name,
                  @RequestParam(value="points",required=false) BigDecimal points,
                  RedirectAttributes flash) {
        boolean ok = service.change(id,action,criterion,name,points);
        flash.addFlashAttribute("notice", ok ? "Ndryshimi u ruajt." :
            "Kontrollo statusin, afatin dhe kriteret. Për hapje duhet të paktën një kriter.");
        return "redirect:/admin/scholarships";
    }
}
