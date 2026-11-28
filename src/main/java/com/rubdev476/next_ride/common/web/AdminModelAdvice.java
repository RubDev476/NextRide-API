package com.rubdev476.next_ride.common.web;

import com.rubdev476.next_ride.common.storage.ImageStorageService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(annotations = Controller.class)
public class AdminModelAdvice {

    private final ImageStorageService imageStorageService;

    public AdminModelAdvice(ImageStorageService imageStorageService) {
        this.imageStorageService = imageStorageService;
    }

    @ModelAttribute("cloudinaryEnabled")
    public boolean cloudinaryEnabled() {
        return imageStorageService.isCloudinaryActive();
    }

    @ModelAttribute("currentUsername")
    public String currentUsername(Authentication authentication) {
        return authentication != null ? authentication.getName() : null;
    }

    @ModelAttribute("isSuperAdmin")
    public boolean isSuperAdmin(Authentication authentication) {
        return hasAuthority(authentication, "ROLE_SUPER_ADMIN");
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin(Authentication authentication) {
        return hasAuthority(authentication, "ROLE_SUPER_ADMIN")
                || hasAuthority(authentication, "ROLE_ADMIN");
    }

    @ModelAttribute("currentRoleLabel")
    public String currentRoleLabel(Authentication authentication) {
        if (hasAuthority(authentication, "ROLE_SUPER_ADMIN")) {
            return "Super Admin";
        }
        if (hasAuthority(authentication, "ROLE_ADMIN")) {
            return "Admin";
        }
        if (hasAuthority(authentication, "ROLE_EMPLOYEE")) {
            return "Empleado";
        }
        return "";
    }

    private boolean hasAuthority(Authentication authentication, String authority) {
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority::equals);
    }
}
