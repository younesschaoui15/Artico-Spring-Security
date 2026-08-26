package com.chaoui.artico.mapper;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.*;
import java.util.stream.Collectors;

public abstract class KeycloakRoleMapper {

    public static Set<GrantedAuthority> convert(Map<String, Object> realmAccessRolesMap, Map<String, Object> clientAccessRolesMap) {
        return getAuthorities(realmAccessRolesMap, clientAccessRolesMap)
            .stream()
            .map(authority -> new SimpleGrantedAuthority("ROLE_" + authority.getAuthority()))
            .collect(Collectors.toSet());
    }

    public static Set<GrantedAuthority> getAuthorities(Map<String, Object> realmAccessAuthoritiesMap, Map<String, Object> clientAccessAuthoritiesMap) {
        Set<GrantedAuthority> authorities = new HashSet<>();
        List<Map<String, Object>> accessRolesMap = List.of(realmAccessAuthoritiesMap, clientAccessAuthoritiesMap);

        accessRolesMap.forEach(map ->
            Optional.ofNullable(map)
                .ifPresent(access -> {
                    if (access.get("roles") instanceof Collection<?> roles) {
                        roles.stream()
                            .map(String.class::cast)
                            .map(String::toUpperCase)
                            .map(SimpleGrantedAuthority::new)
                            .forEach(authorities::add);
                    }
                })
        );

        return authorities;
    }
}
