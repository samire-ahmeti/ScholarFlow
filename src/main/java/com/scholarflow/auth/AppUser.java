package com.scholarflow.auth;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="users")
public class AppUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="full_name", length=120)
    private String fullName;
    private String email;
    @Column(name="password_hash")
    private String passwordHash;
    private boolean enabled = true;
    @ManyToMany
    @JoinTable(name="user_roles", joinColumns=@JoinColumn(name="user_id"),
               inverseJoinColumns=@JoinColumn(name="role_id"))
    private Set<AppRole> roles = new HashSet<>();

    protected AppUser() {}
    AppUser(String name, String email, String hash, AppRole role) {
        this.fullName = name;
        this.email = email;
        this.passwordHash = hash;
        roles.add(role);
    }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isEnabled() { return enabled; }
    public Set<AppRole> getRoles() { return Set.copyOf(roles); }
}
