package com.scholarflow.auth;

import jakarta.validation.constraints.*;

public record Registration(
    @NotBlank @Size(min=2,max=120) String fullName,
    @NotBlank @Email @Size(max=255) String email,
    @NotBlank @Size(min=12,max=72) String password,
    @NotBlank String confirmation
) {
    public Registration {
        fullName = fullName == null ? "" : fullName.strip();
        email = email == null ? "" : email.strip();
    }
    @Override public String toString() { return "Registration[private]"; }
}
