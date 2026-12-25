package com.scholarflow.auth;

import java.util.Locale;
import java.nio.charset.StandardCharsets;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class Accounts implements UserDetailsService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    public Accounts(UserRepository users, RoleRepository roles, PasswordEncoder encoder) {
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
    }

    @Transactional
    public boolean register(Registration form) {
        String email = form.email().toLowerCase(Locale.ROOT);
        if (!form.password().equals(form.confirmation()) ||
                form.password().getBytes(StandardCharsets.UTF_8).length > 72 ||
                users.existsByEmailIgnoreCase(email)) return false;
        AppRole student = roles.findByName("STUDENT").orElseThrow(
                () -> new IllegalStateException("Mungon roli STUDENT në tabelën roles"));
        users.saveAndFlush(new AppUser(form.fullName(), email, encoder.encode(form.password()), student));
        return true;
    }

    @Override
    @Transactional(readOnly=true)
    public UserDetails loadUserByUsername(String email) {
        var user = users.findByEmailIgnoreCase(email.strip())
            .orElseThrow(() -> new UsernameNotFoundException("Llogaria nuk u gjet"));
        return User.withUsername(user.getEmail())
            .password(user.getPasswordHash()).disabled(!user.isEnabled())
            .roles(user.getRoles().stream().map(AppRole::getName).toArray(String[]::new))
            .build();
    }
}
