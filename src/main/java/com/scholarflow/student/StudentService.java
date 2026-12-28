package com.scholarflow.student;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class StudentService {
    private final ProfileRepository profiles;
    private final ApplicationRepository applications;

    public StudentService(ProfileRepository profiles, ApplicationRepository applications) {
        this.profiles = profiles;
        this.applications = applications;
    }

    private Long user(String email) {
        Long id = profiles.activeUser(email);
        if (id == null) throw new org.springframework.security.access.AccessDeniedException("Llogari joaktive");
        return id;
    }

    public StudentProfile profile(String email) {
        return profiles.findByUserId(user(email)).orElse(null);
    }

    @Transactional
    public void save(String email, ProfileForm form) {
        Long id = user(email);
        var profile = profiles.findByUserId(id).orElseGet(() -> new StudentProfile(id));
        profile.update(form);
        profiles.saveAndFlush(profile);
    }

    public List<ApplicationRepository.Summary> history(StudentProfile profile) {
        return profile == null ? List.of() : applications.history(profile.getId());
    }

    @Transactional
    public boolean apply(String email, long scholarship) {
        var profile = profile(email);
        return profile != null && applications.submit(profile.getId(), scholarship) == 1;
    }
}
