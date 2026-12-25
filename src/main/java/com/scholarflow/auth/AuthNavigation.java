package com.scholarflow.auth;

import java.security.Principal;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class AuthNavigation {
    @ModelAttribute("accountState")
    public String state(Principal user) { return user == null ? "guest" : "signedIn"; }
}
