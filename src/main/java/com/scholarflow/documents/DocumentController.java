package com.scholarflow.documents;

import java.io.IOException;
import java.security.Principal;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DocumentController {
    private final DocumentService service;
    public DocumentController(DocumentService service) { this.service=service; }

    @GetMapping("/student/documents")
    String student(Principal user,Model model) {
        model.addAttribute("items",service.applications(user.getName()));
        model.addAttribute("files",service.list(user.getName(),null));
        return "my-documents";
    }

    @GetMapping("/committee/documents")
    String member(@RequestParam("application") long application,Principal user,Model model) {
        model.addAttribute("files",service.list(user.getName(),application));
        return "review-documents";
    }

    @PostMapping("/student/documents")
    String upload(@RequestParam("application") long application,@RequestParam("file") MultipartFile file,
                  Principal user,RedirectAttributes flash) {
        boolean ok;
        try {
            ok=service.upload(application,user.getName(),file);
        } catch (IOException ex) {
            ok=false;
        }
        flash.addFlashAttribute("notice",ok ? "Dokumenti u ruajt." :
            "Kontrollo afatin, formatin PDF, madhësinë dhe nëse ky emër është përdorur. Lejohen deri në 5 dokumente.");
        return "redirect:/student/documents";
    }

    @PostMapping("/student/documents/delete")
    String delete(@RequestParam("application") long application,@RequestParam("id") long id,
                  Principal user,RedirectAttributes flash) {
        flash.addFlashAttribute("notice",service.delete(application,id,user.getName())
            ? "Dokumenti u hoq." : "Dokumenti nuk mund të hiqet.");
        return "redirect:/student/documents";
    }

    @GetMapping("/student/documents/download")
    ResponseEntity<byte[]> studentDownload(@RequestParam("id") long id,Principal user) {
        return download(id,user,false);
    }
    @GetMapping("/committee/documents/download")
    ResponseEntity<byte[]> memberDownload(@RequestParam("id") long id,Principal user) {
        return download(id,user,true);
    }
    private ResponseEntity<byte[]> download(long id,Principal user,boolean member) {
        return service.read(id,user.getName(),member).map(bytes -> ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .cacheControl(CacheControl.noStore())
            .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=dokument-"+id+".pdf")
            .body(bytes)).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
