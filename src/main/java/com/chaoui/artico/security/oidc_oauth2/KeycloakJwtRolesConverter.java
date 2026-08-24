package com.chaoui.artico.security.oidc_oauth2;

import com.chaoui.artico.mapper.KeycloakRoleMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

// To Override default authority/role mapping
@Component
public class KeycloakJwtRolesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Value("${spring.security.oauth2.client.registration.keycloak.client-id}")
    private String clientId;

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Map<String, Object> realmAccessMap = Optional.ofNullable(jwt.getClaimAsMap("realm_access")).orElse(Map.of());
        @SuppressWarnings("unchecked")
        Map<String, Object> resourceAccessMap = Optional.ofNullable(jwt.getClaimAsMap("resource_access"))
            .map(map -> (Map<String, Object>) map.get(clientId))
            .orElse(Map.of());

        Set<GrantedAuthority> authorities = KeycloakRoleMapper.convert(realmAccessMap, resourceAccessMap);
        System.out.println("# [Resource Server JWT] User Mapped roles: " + authorities);

        return authorities;
    }
}
