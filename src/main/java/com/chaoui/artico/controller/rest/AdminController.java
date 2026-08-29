package com.chaoui.artico.controller.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
@RequestMapping("/api/v1/admin")
public class AdminController {

    @GetMapping("/test-access")
    public ResponseEntity<Map<String, Object>> testAccess(@AuthenticationPrincipal OidcUser user) {
        return ResponseEntity.ok(Map.of(
            "Message", "Access granted",
            "User's Full Name", user.getName(),
            "Username", user.getPreferredUsername(),
            "E-mail", user.getEmail(),
            "Roles", user.getAuthorities().toString(),
            "Principal Details", user
        ));
    }
}
