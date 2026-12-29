package com.marketing.config;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Adds currentUser / isAdmin / canEdit to every page so templates can show or hide buttons. */
@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute("currentUser")
    public String currentUser() {
        Authentication a = auth();
        return a == null ? null : a.getName();
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin() {
        return hasRole("ROLE_ADMIN");
    }

    @ModelAttribute("canEdit")
    public boolean canEdit() {
        return hasRole("ROLE_ADMIN") || hasRole("ROLE_MARKETING");
    }

    private Authentication auth() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !a.isAuthenticated() || a instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return a;
    }

    private boolean hasRole(String role) {
        Authentication a = auth();
        return a != null && a.getAuthorities().stream().anyMatch(g -> role.equals(g.getAuthority()));
    }
}
