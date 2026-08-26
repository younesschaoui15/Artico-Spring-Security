package com.chaoui.artico.service;

import com.chaoui.artico.entity.Admin;
import com.chaoui.artico.entity.Author;
import com.chaoui.artico.entity.Moderator;
import com.chaoui.artico.entity.User;
import com.chaoui.artico.enums.AdminLevel;
import com.chaoui.artico.enums.Role;
import com.chaoui.artico.enums.UserStatus;
import com.chaoui.artico.exception.UserAlreadyRegisteredException;
import com.chaoui.artico.repository.UserRepository;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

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

        User user = getUserBasedOnRole(oidcUser);

        return userRepository.save(user);
    }

    private User getUserBasedOnRole(OidcUser oidcUser) {
        Set<String> authorities = oidcUser.getAuthorities().stream()
            .filter(a -> a.getAuthority() != null)
            .map(a -> a.getAuthority().toUpperCase())
            .map(a -> a.startsWith("ROLE_") ? a : "ROLE_" + a)
            .collect(Collectors.toSet());

        if (authorities.contains(Role.ROLE_ADMIN.name()) || authorities.contains(Role.ROLE_SUPER_ADMIN.name())) {
            return Admin.builder()
                .firstName(oidcUser.getGivenName())
                .lastName(oidcUser.getFamilyName())
                .email(oidcUser.getEmail())
                .status(Boolean.TRUE.equals(oidcUser.getEmailVerified()) ? UserStatus.ACTIVE : UserStatus.INACTIVE)
                .level(authorities.contains(Role.ROLE_SUPER_ADMIN.name()) ? AdminLevel.SUPER_ADMIN : AdminLevel.BASIC)
                .build();
        } else if (authorities.contains(Role.ROLE_MODERATOR.name())) {
            return Moderator.builder()
                .firstName(oidcUser.getGivenName())
                .lastName(oidcUser.getFamilyName())
                .email(oidcUser.getEmail())
                .status(Boolean.TRUE.equals(oidcUser.getEmailVerified()) ? UserStatus.ACTIVE : UserStatus.INACTIVE)
                .publicUsername(oidcUser.getPreferredUsername() + "_public")
                .visible(true)
                .build();
        } else if (authorities.contains(Role.ROLE_AUTHOR.name())) {
            return Author.builder()
                .firstName(oidcUser.getGivenName())
                .lastName(oidcUser.getFamilyName())
                .email(oidcUser.getEmail())
                .status(Boolean.TRUE.equals(oidcUser.getEmailVerified()) ? UserStatus.ACTIVE : UserStatus.INACTIVE)
                .nickname("Author-" + oidcUser.getPreferredUsername())
                .build();
        } else {
            return User.builder()
                .firstName(oidcUser.getGivenName())
                .lastName(oidcUser.getFamilyName())
                .email(oidcUser.getEmail())
                .status(Boolean.TRUE.equals(oidcUser.getEmailVerified()) ? UserStatus.ACTIVE : UserStatus.INACTIVE)
                .build();
        }
    }
}
