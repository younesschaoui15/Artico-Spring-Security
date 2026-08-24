package com.chaoui.artico.security.oidc_oauth2;

import com.chaoui.artico.model.CustomOidcUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

// To Override default authority/role mapping
@Component
public class KeycloakJwtPrincipalConverter implements Converter<Jwt, OAuth2AuthenticatedPrincipal> {

    @Value("${spring.security.oauth2.client.registration.keycloak.client-id}")
    private String clientId;

    @Override
    public OAuth2AuthenticatedPrincipal convert(Jwt jwt) {
        CustomOidcUser customUser = new CustomOidcUser(jwt, clientId);
        System.out.println("# [Resource Server JWT] Custom User : " + customUser);

        //Add the user details to the "Security context holder"
        return customUser;
    }
}
