package com.chaoui.artico.model;

import com.chaoui.artico.mapper.KeycloakRoleMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.LocalDateTime;
import java.util.*;

@AllArgsConstructor
@Data
public class CustomOidcUser implements OidcUser {

    private String username;
    private String email;
    private Collection<? extends GrantedAuthority> authorities = new ArrayList<>();
    private Map<String, Object> claims = new HashMap<>();
    private OidcUserInfo userInfo;
    private OidcIdToken IdToken;
    private LocalDateTime lastLogin;
    private boolean isEnabled;
    private boolean isAccountExpired;
    private boolean isAccountLocked;

    public CustomOidcUser(String username, Collection<? extends GrantedAuthority> authorities, LocalDateTime lastLogin, boolean isEnabled) {
        this.username = username;
        this.authorities = authorities;
        this.lastLogin = lastLogin;
        this.isEnabled = isEnabled;
    }

    @SuppressWarnings("unchecked")
    public CustomOidcUser(OidcUser oidcUser, String clientId) {
        username = oidcUser.getPreferredUsername();
        email = oidcUser.getUserInfo().getEmail();
        claims = oidcUser.getClaims();
        userInfo = oidcUser.getUserInfo();
        IdToken = oidcUser.getIdToken();
        lastLogin = LocalDateTime.now();
        isEnabled = oidcUser.getEmailVerified();


        Map<String, Object> claims = new HashMap<>();
        if (oidcUser.getClaims() != null)
            claims = oidcUser.getClaims();
        else if (oidcUser.getUserInfo() != null)
            claims = oidcUser.getUserInfo().getClaims();
        else if (oidcUser.getIdToken() != null)
            claims = oidcUser.getIdToken().getClaims();

        if (!claims.isEmpty()) {
            Map<String, Object> realmAccessMap = (Map<String, Object>) claims.getOrDefault("realm_access", Map.of());
            @SuppressWarnings("unchecked")
            Map<String, Object> resourceAccessMap = Optional.ofNullable(claims.getOrDefault("resource_access", Map.of()))
                .map(Map.class::cast)
                .map(map -> (Map<String, Object>) map.get(clientId))
                .orElse(Map.of());

            authorities = KeycloakRoleMapper.getAuthorities(realmAccessMap, resourceAccessMap);
        }
    }

    @SuppressWarnings("unchecked")
    public CustomOidcUser(Jwt jwt, String clientId) {
        System.out.println("# [Resource Server JWT] User preferred_username: " + jwt.getClaimAsString("preferred_username"));

        username = jwt.getClaimAsString("preferred_username");
        email = jwt.getClaimAsString("email");
        claims = jwt.getClaims();
        userInfo = null;
        IdToken = new OidcIdToken(jwt.getTokenValue(), jwt.getIssuedAt(), jwt.getExpiresAt(), jwt.getClaims());
        lastLogin = LocalDateTime.now();
        isEnabled = Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"));

        if (!claims.isEmpty()) {
            Map<String, Object> realmAccessMap = (Map<String, Object>) claims.getOrDefault("realm_access", Map.of());
            @SuppressWarnings("unchecked")
            Map<String, Object> resourceAccessMap = Optional.ofNullable(claims.getOrDefault("resource_access", Map.of()))
                .map(Map.class::cast)
                .map(map -> (Map<String, Object>) map.get(clientId))
                .orElse(Map.of());

            authorities = KeycloakRoleMapper.getAuthorities(realmAccessMap, resourceAccessMap);
        }
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public Map<String, Object> getClaims() {
        return claims;
    }

    @Override
    public @Nullable OidcUserInfo getUserInfo() {
        return userInfo;
    }

    @Override
    public OidcIdToken getIdToken() {
        return IdToken;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return Map.of();
    }

    @Override
    public @Nullable String getName() {
        return userInfo != null ? userInfo.getFullName() : null;
    }
}
