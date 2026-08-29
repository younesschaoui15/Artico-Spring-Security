package com.chaoui.artico.controller.rest;

import com.chaoui.artico.dto.TestValidationDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controller for public endpoints.
 * No authentication is required for these endpoints.
 */
@RestController
@RequestMapping("/api/v1/public")
public class PublicController {

    @GetMapping("/test-access")
    public ResponseEntity<Map<String, Object>> testAccess() {
        return ResponseEntity.ok(Map.of(
            "Message", "Access granted (Public endpoint)"
        ));
    }

    @GetMapping("/test-validation")
    public ResponseEntity<Map<String, Object>> testValidation(@Valid @RequestBody TestValidationDTO dto) {
        System.out.println("# Test Validation DTO: " + dto);
        return ResponseEntity.ok(Map.of(
            "Message", "Validation test passed",
            "Request", dto.toString()
        ));
    }

    /**
     * Health check endpoint - useful for load balancers and monitoring.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        // Simulate a health check by returning a simple message
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "message", "Application is running"
        ));
    }

    /**
     * Public information endpoint - no authentication needed.
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> info() {
        // Return some basic application information
        return ResponseEntity.ok(Map.of(
            "application", "Artico Spring Boot App",
            "version", "1.0.0",
            "authentication", "Keycloak OAuth2/OIDC"
        ));
    }
}
