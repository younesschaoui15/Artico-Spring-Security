package com.chaoui.artico.security.oidc_oauth2;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Component
public class CustomAuthEventListener {
    private static final Logger log = LoggerFactory.getLogger(CustomAuthEventListener.class);

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        Authentication authentication = event.getAuthentication();
        Object principal = authentication.getPrincipal();

        if (principal != null)
            System.out.println("# Principal object type: " + principal.getClass().getSimpleName());

        switch (principal) {
            case OidcUser oidcUser -> {
                log.info("Successful authentication (OIDC login) for user: {}", oidcUser.getEmail());
                System.out.println("""
                    # Custom Auth Event Listener (Authentication Success - OIDC):
                        Subject : %s
                        Username : %s
                        Full Name : %s
                        Email : %s
                        Authenticated : %s
                    """.formatted(
                    oidcUser.getSubject(),
                    oidcUser.getPreferredUsername(),
                    oidcUser.getFullName(),
                    oidcUser.getEmail(),
                    authentication.isAuthenticated()));
            }
            case Jwt jwt -> {
                log.info("Successful authentication (Resource Server) for user: {}", jwt.getSubject());
                System.out.println("""
                    # Custom Auth Event Listener (Authentication Success - JWT):
                        Subject : %s
                        Username : %s
                        Full Name : %s
                        Email : %s
                        Authenticated : %s
                    """.formatted(
                    jwt.getSubject(),
                    jwt.getClaimAsString("preferred_username"),
                    jwt.getClaimAsString("name"),
                    jwt.getClaimAsString("email"),
                    authentication.isAuthenticated()));
            }
            case OAuth2AuthenticatedPrincipal customPrincipal -> {
                log.info("Successful authentication (Custom Principal) for user: {}", customPrincipal.getName());
                System.out.println("""
                    # Custom Auth Event Listener (Authentication Success - Custom Principal):
                        Name : %s
                        Authenticated : %s
                    """.formatted(
                    customPrincipal.getName(),
                    authentication.isAuthenticated()));
            }
            case null, default -> {
                log.info("Successful authentication for: {}", authentication.getName());
                System.out.println("""
                    # Custom Auth Event Listener (Authentication Success):
                        Name : %s
                    """.formatted(authentication.getName()));
            }
        }
    }

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        Authentication authentication = event.getAuthentication();

        Map<String, Object> info = switch (authentication) {
            case BearerTokenAuthenticationToken auth -> {
                Map<String, Object> jwt = new HashMap<>();

                if (!auth.getToken().isBlank()) {
                    String[] parts = auth.getToken().split("\\.");
                    String payload = new String(
                        Base64.getUrlDecoder().decode(parts[1]),
                        StandardCharsets.UTF_8
                    );

                    ObjectMapper objectMapper = new ObjectMapper();
                    jwt = objectMapper.readValue(
                        payload,
                        new TypeReference<Map<String, Object>>() {
                        }
                    );
                }

                yield Map.of(
                    "username", jwt.getOrDefault("preferred_username", "NULL"),
                    "fullName", jwt.getOrDefault("name", "NULL"),
                    "email", jwt.getOrDefault("email", "NULL")
                );
            }
            case JwtAuthenticationToken auth -> {
                Jwt jwt = auth.getToken();

                yield Map.of(
                    "username", Objects.requireNonNull(jwt.getClaimAsString("preferred_username")),
                    "fullName", Objects.requireNonNull(jwt.getClaimAsString("name")),
                    "email", Objects.requireNonNull(jwt.getClaimAsString("email"))
                );
            }
            default -> {
                yield Map.of(
                    "username", "NULL",
                    "fullName", "NULL",
                    "email", "NULL"
                );
            }
        };

        log.warn("Authentication failed for user: {}", info.get("username"));

        System.out.println("""
            # Custom Auth Event Listener (Authentication Failure):
                Auth Type : %s
                Username : %s
                Full Name : %s
                Email : %s
                Authenticated : %s
            """.formatted(
            authentication.getClass().getSimpleName(),
            info.get("username"),
            info.get("fullName"),
            info.get("email"),
            authentication.isAuthenticated()));
    }
}
