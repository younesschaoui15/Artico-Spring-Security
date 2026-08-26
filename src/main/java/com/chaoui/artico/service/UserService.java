package com.chaoui.artico.service;

import com.chaoui.artico.entity.User;
import com.chaoui.artico.enums.UserStatus;
import com.chaoui.artico.exception.UserAlreadyRegisteredException;
import com.chaoui.artico.repository.UserRepository;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findByEmail(@NotBlank String email) {
        return userRepository.findByEmail(email);
    }

    public User registerNewUser(OidcUser oidcUser) throws UserAlreadyRegisteredException {
        if (userRepository.findByEmail(oidcUser.getEmail()).isPresent()) {
            throw new UserAlreadyRegisteredException("User with email address '%s' already registered.".formatted(oidcUser.getEmail()));
        }

        User user = new User();
        user.setFirstName(oidcUser.getGivenName());
        user.setLastName(oidcUser.getFamilyName());
        user.setEmail(oidcUser.getEmail());
        user.setStatus(Boolean.TRUE.equals(oidcUser.getEmailVerified()) ? UserStatus.ACTIVE : UserStatus.INACTIVE);

        return userRepository.save(user);
    }
}
