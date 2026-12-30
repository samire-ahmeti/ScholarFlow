package com.scholarflow.publication;

import org.springframework.web.bind.annotation.*;

@ControllerAdvice(basePackages="com.scholarflow.ranking")
public class PublicationNavigation {
    @ModelAttribute("publicationEnabled")
    public boolean enabled() { return true; }
}
