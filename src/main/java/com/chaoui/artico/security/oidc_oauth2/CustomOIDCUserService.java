package com.chaoui.artico.security.oidc_oauth2;

import com.chaoui.artico.entity.User;
import com.chaoui.artico.exception.UserAlreadyRegisteredException;
import com.chaoui.artico.model.CustomOidcUser;
import com.chaoui.artico.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class CustomOIDCUserService extends OidcUserService {

    private final UserService userService;
    @Value("${spring.security.oauth2.client.registration.keycloak.client-id}")
    private String clientId;

    public CustomOIDCUserService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser user = super.loadUser(userRequest);

        System.out.printf("""
            ### Custom OIDC User Service (Default User): ###
                # User : %s
                # Email Verified : %s
            %n""",
            user.getPreferredUsername(),
            user.getEmailVerified());

        //Create new user in the database
        try {
            User userEntity = userService.registerNewUser(user);
            System.out.printf("""
                # New user registered :
                    %s
                %n""",  userEntity);
        } catch (UserAlreadyRegisteredException e) {
            System.out.printf("# User with email '%s' already registered %n", user.getEmail());
        }

        CustomOidcUser customUser = new CustomOidcUser(user, clientId);
//        System.out.println("# Custom User : " + customUser);

        //Add the user details to the "Security context holder"
        return customUser;
    }
}
