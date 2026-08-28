package com.chaoui.artico.security;

import com.chaoui.artico.security.oidc_oauth2.CustomOIDCUserService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Value("${app.request-mapping.auth}")
    private String authRequestMapping;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           @Qualifier("userAuthoritiesMapper") GrantedAuthoritiesMapper userAuthoritiesMapper,
                                           @Qualifier("customJwtConverter") JwtAuthenticationConverter jwtAuthenticationConverter,
                                           OidcClientInitiatedLogoutSuccessHandler oidcLogout,
                                           CustomOIDCUserService customOidcUserService,
                                           AccessDeniedHandler customAccessDeniedHandler,
                                           @Qualifier("customAuthenticationEntryPoint") AuthenticationEntryPoint customAuthenticationEntryPoint) throws Exception {

        return http
            // Disable CSRF for stateless APIs (tokens provide protection)
            .csrf(conf -> conf.disable())
            // Use stateless sessions - no server-side session storage
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    //Public authentication endpoints
                    authRequestMapping + "/**",
                    "/login/**",
                    "/logout/**",
                    "/oauth2/**",
                    //Public API endpoints
                    "/api/v1/public/**",
                    //Public Swagger endpoints
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    //Public Acuator endpoints
                    "/actuator/health",
                    //Public error endpoints
                    "/error/**"
                ).permitAll()
                .requestMatchers("/actuator/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                .requestMatchers("/api/**").authenticated()
                .anyRequest().authenticated()
            )
            //To treat the app as an OAuth2 Resource Server and authenticate requests using JWT Bearer tokens
            //Enables JWT-based resource server auth (validates signature/issuer, populates Jwt principal)
            .oauth2ResourceServer(oauth2 -> oauth2
                //overrides default authority/roles mapping
                .jwt(conf -> conf
                    .jwtAuthenticationConverter(jwtAuthenticationConverter)
                )
                //.accessDeniedHandler(customAccessDeniedHandler) //for "403 Forbidden" access exceptions
                .authenticationEntryPoint(customAuthenticationEntryPoint) //for "401 Unauthorized" authentication exceptions
            )
            //Redirects to generated login page at /login and lists all configured OAuth2 clients as clickable links (e.g., Keycloak, Google, etc.)
            .oauth2Login(oauth2 -> oauth2
                .userInfoEndpoint(conf -> conf
                    .oidcUserService(customOidcUserService) //Overrides the default OIDC user service
                    .userAuthoritiesMapper(userAuthoritiesMapper)
                )
                //Overrides the default /login page URL and redirects unauthenticated users directly to that URI instead of showing Spring's picker page
                //.loginPage("/oauth2/authorization/keycloak")
                //.defaultSuccessUrl("/api/v1/public/info", true) //To redirect always to a specific page after successful login
            )
            .logout(logout -> logout
                .logoutSuccessHandler(oidcLogout)
            )
            // Custom error handlers
            .exceptionHandling(ex -> ex
                //.authenticationEntryPoint(customAuthenticationEntryPoint) //for "401 Unauthorized" authentication exceptions
                .accessDeniedHandler(customAccessDeniedHandler) //for "403 Forbidden" access exceptions
            )
            .build();
    }

}
