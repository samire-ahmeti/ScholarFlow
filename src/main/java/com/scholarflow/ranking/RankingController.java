package com.scholarflow.ranking;

import java.util.Objects;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class RankingController {
    private final RankingService service;
    public RankingController(RankingService service) { this.service=service; }

    @GetMapping("/admin/rankings")
    String list(@RequestParam(value="id",required=false) Long id,Model model) {
        var all=service.list();
        model.addAttribute("offers",all);
        var selected=all.stream().filter(o -> id==null || Objects.equals(o.get("id"),id))
            .findFirst().orElse(null);
        if (selected!=null) {
            var rows=service.ranking(((Number)selected.get("id")).longValue());
            boolean tie=rows.stream().anyMatch(r -> "TIE".equals(r.get("outcome")));
            long received=((Number)selected.get("received")).longValue();
            model.addAttribute("selected",selected);
            model.addAttribute("rows",rows);
            model.addAttribute("ready",received>0 && received==rows.size() && !tie);
            model.addAttribute("summary",RankingService.readiness(received,rows.size(),tie));
        }
        return "rankings";
    }
}
