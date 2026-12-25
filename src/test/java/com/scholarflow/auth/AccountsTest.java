package com.scholarflow.auth;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AccountsTest {
    @Autowired Accounts accounts;
    @Autowired PasswordEncoder encoder;

    @Test void registersStudentWithProtectedPasswordAndRejectsDuplicate() {
        String email = UUID.randomUUID() + "@example.invalid";
        String pass = UUID.randomUUID().toString();
        assertTrue(accounts.register(new Registration("Student Test", email, pass, pass)));
        var user = accounts.loadUserByUsername(email);
        assertNotEquals(pass, user.getPassword());
        assertTrue(encoder.matches(pass, user.getPassword()));
        assertEquals(1, user.getAuthorities().size());
        assertEquals("ROLE_STUDENT", user.getAuthorities().iterator().next().getAuthority());
        assertFalse(accounts.register(new Registration("Student Test", email.toUpperCase(java.util.Locale.ROOT), pass, pass)));
    }

    @Test void rejectsMismatchedPasswords() {
        String pass = UUID.randomUUID().toString();
        assertFalse(accounts.register(new Registration("Student Test", "test@example.invalid", pass, pass+"x")));
    }
}
