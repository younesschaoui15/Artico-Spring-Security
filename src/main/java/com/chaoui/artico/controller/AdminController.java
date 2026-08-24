package com.chaoui.artico.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/test-access")
    public ResponseEntity<String> testAccess() {
        return ResponseEntity.ok("Access granted");
    }
}
