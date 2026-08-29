package com.chaoui.artico.controller.rest;

import com.chaoui.artico.entity.Moderator;
import com.chaoui.artico.service.ModeratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/moderator")
@PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN', 'SUPER_ADMIN')")
public class ModeratorController {

    private final ModeratorService moderatorService;

    @Autowired
    public ModeratorController(ModeratorService moderatorService) {
        this.moderatorService = moderatorService;
    }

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

    @GetMapping("/")
    public ResponseEntity<List<Moderator>> getModerators() {
        return ResponseEntity.ok(moderatorService.getAllModerators());
    }

    @GetMapping("/{id}")
    public Moderator getModerators(@PathVariable Long id) {
        var mod = moderatorService.getModeratorById(id);

        return mod;
    }
}
