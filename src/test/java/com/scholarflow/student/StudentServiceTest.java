package com.scholarflow.student;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;

class StudentServiceTest {
    private final ProfileRepository profiles = mock(ProfileRepository.class);
    private final ApplicationRepository applications = mock(ApplicationRepository.class);
    private final StudentService service = new StudentService(profiles, applications);

    @Test void rejectsMissingProfile() {
        when(profiles.activeUser("a@b.com")).thenReturn(8L);
        when(profiles.findByUserId(8L)).thenReturn(Optional.empty());
        assertFalse(service.apply("a@b.com", 2L));
        verifyNoInteractions(applications);
    }

    @Test void onlyReportsSuccessForInsertedApplication() {
        var profile = mock(StudentProfile.class);
        when(profile.getId()).thenReturn(5L);
        when(profiles.activeUser("a@b.com")).thenReturn(8L);
        when(profiles.findByUserId(8L)).thenReturn(Optional.of(profile));
        when(applications.submit(5L, 2L)).thenReturn(1, 0);
        assertTrue(service.apply("a@b.com", 2L));
        assertFalse(service.apply("a@b.com", 2L));
    }
}
