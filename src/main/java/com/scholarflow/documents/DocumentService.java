package com.scholarflow.documents;

import java.util.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentService {
    private final DocumentRepository repo;
    public DocumentService(DocumentRepository repo) { this.repo=repo; }
    public List<Map<String,Object>> applications(String email) { return repo.applications(email); }
    public List<Map<String,Object>> list(String email,Long application) { return repo.list(email,application); }
    public Optional<byte[]> read(long id,String email,boolean member) { return repo.read(id,email,member); }

    @Transactional
    public boolean upload(long application,String email,MultipartFile file) throws IOException {
        String name=file.getOriginalFilename();
        if (name==null || name.length()>180 || name.length()<5 || name.contains("/")
            || name.indexOf(92)>=0 || name.chars().anyMatch(Character::isISOControl)
            || !name.toLowerCase(Locale.ROOT).endsWith(".pdf")
            || !"application/pdf".equalsIgnoreCase(file.getContentType())
            || file.getSize()>1048576 || file.getSize()<12) return false;
        if (!repo.lock(application,email)) return false;
        byte[] data=file.getBytes();
        if (data.length<12 || data.length>1048576) return false;
        String start=new String(data,0,5,StandardCharsets.US_ASCII);
        int n=Math.min(data.length,1024);
        String tail=new String(data,data.length-n,n,StandardCharsets.ISO_8859_1);
        return start.equals("%PDF-") && tail.stripTrailing().endsWith("%%EOF")
            && repo.store(application,name,data);
    }

    @Transactional
    public boolean delete(long application,long id,String email) {
        return repo.lock(application,email) && repo.remove(application,id);
    }
}
