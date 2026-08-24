package com.chaoui.artico.security;

import com.chaoui.artico.mapper.KeycloakRoleMapper;
import com.chaoui.artico.security.oidc_oauth2.KeycloakJwtPrincipalConverter;
import com.chaoui.artico.security.oidc_oauth2.KeycloakJwtRolesConverter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import tools.jackson.databind.ObjectMapper;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Configuration
public class BeansConfig {

    //Authority/Role Mapper for Resource Server authentication
    @Bean(name = "customJwtConverter")
    JwtAuthenticationConverter jwtAuthenticationConverter(KeycloakJwtRolesConverter rolesConverter,
                                                          KeycloakJwtPrincipalConverter principalConverter) {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        //Here we replace the default authentication converter with the custom role converter "KeycloakJwtRolesConverter"
        converter.setJwtGrantedAuthoritiesConverter(rolesConverter);
        converter.setJwtPrincipalConverter(principalConverter);

        return converter;
    }

    //Authority/Role Mapper for OAuth2 login
    @SuppressWarnings("unchecked")
    @Bean(name = "userAuthoritiesMapper")
    GrantedAuthoritiesMapper userAuthoritiesMapper() {
        return authorities -> {
            //System.out.println("# [OAuth2 login] User Authorities: " + authorities);
            Set<GrantedAuthority> mappedRoles = new HashSet<>();

            authorities.forEach(authority -> {
                //Case of OidcUserAuthority (OIDC login) or SimpleGrantedAuthority (OAuth2 login)
                if (authority instanceof OidcUserAuthority oidcUserAuthority) {
                    OidcUserInfo userInfo = oidcUserAuthority.getUserInfo();

                    if (userInfo == null) return;

                    Map<String, Object> claims = userInfo.getClaims();

                    // realm_access & resource_access
                    Map<String, Object> realmAccessMap = (Map<String, Object>) claims.get("realm_access");
                    Map<String, Object> resourceAccessMap = (Map<String, Object>) claims.get("resource_access");

                    mappedRoles.addAll(KeycloakRoleMapper.convert(realmAccessMap, resourceAccessMap));
                }

                //After CustomOidcUserService returns the CustomOidcUser model
                else if (authority instanceof SimpleGrantedAuthority sga) {
                    mappedRoles.add(sga.getAuthority().startsWith("ROLE_") ? sga : new SimpleGrantedAuthority("ROLE_" + sga.getAuthority()));
                }
            });

            System.out.println("# [OAuth2 login] User Mapped Roles: " + mappedRoles);
            return mappedRoles;
        };
    }

    //Logout success handler
    @Bean
    OidcClientInitiatedLogoutSuccessHandler logoutSuccessHandler(ClientRegistrationRepository clientRegistrationRepository) {
        OidcClientInitiatedLogoutSuccessHandler oidcLogout = new OidcClientInitiatedLogoutSuccessHandler(clientRegistrationRepository);
        oidcLogout.setPostLogoutRedirectUri("{baseUrl}/");

        return oidcLogout;
    }

    /**
     * This is to handle "Access Denied", "403 Forbidden" exceptions (Not 401 UNAUTHORIZED ones)
     * valid authentication and JWT but insufficient role/authority
     */
    @Bean(name = "customAccessDeniedHandler") //This can be written as @Component too
    public AccessDeniedHandler accessDeniedHandler(ObjectMapper objectMapper) {
        return (request, response, accessDeniedException) -> {
            final Logger log = LoggerFactory.getLogger(AccessDeniedHandler.class);

            String principal = (SecurityContextHolder.getContext().getAuthentication() != null)
                ? SecurityContextHolder.getContext().getAuthentication().getName()
                : "anonymous";

            log.warn("Access denied for user '{}' on {} {}: {}",
                principal, request.getMethod(), request.getRequestURI(), accessDeniedException.getMessage());

            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

            Map<String, Object> body = Map.of(
                "status", HttpServletResponse.SC_FORBIDDEN,
                "error", "Forbidden",
                "message", "You do not have permission to access this resource",
                "path", request.getRequestURI()
            );

            objectMapper.writeValue(response.getWriter(), body);
        };
    }

    /**
     * This is to handle "Authentication error", "401 Unauthorized" exceptions
     * invalid authentication/expired JWT...
     * [ATTENTION] This wins over OAuth2Login's default (redirection to the login page)
     *
     */
    @Bean(name = "customAuthenticationEntryPoint") //This can be written as @Component too
    public AuthenticationEntryPoint authenticationEntryPoint(ObjectMapper objectMapper) {
        return (HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) -> {
            final Logger log = LoggerFactory.getLogger(AuthenticationEntryPoint.class);

            log.warn("Unauthenticated access attempt on {} {}: {}",
                request.getMethod(), request.getRequestURI(), authException.getMessage());
            System.out.printf("Unauthenticated access attempt on %s %s: %s",
                request.getMethod(), request.getRequestURI(), authException.getMessage());

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

            Map<String, Object> body = Map.of(
                "status", HttpServletResponse.SC_UNAUTHORIZED,
                "error", "Unauthorized",
                "message", "Authentication is required to access this resource",
                "path", request.getRequestURI()
            );

            objectMapper.writeValue(response.getWriter(), body);
        };
    }
}
