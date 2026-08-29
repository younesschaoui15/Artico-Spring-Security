package com.chaoui.artico.controller.rest;

import com.chaoui.artico.entity.Author;
import com.chaoui.artico.service.AuthorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN', 'SUPER_ADMIN')")
@RequestMapping("/api/v1/author")
public class AuthorController {

    private final AuthorService authorService;

    @Autowired
    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @GetMapping("/test-access")
    public ResponseEntity<Map<String, Object>> testAccess(@AuthenticationPrincipal OidcUser user) {
        return ResponseEntity.ok(Map.of(
            "Message", "Access granted",
            "User's Full Name", user.getName(),
            "Username", user.getPreferredUsername(),
            "E-mail", user.getEmail(),
            "Roles", user.getAuthorities().toString(),
            "Principal Details", user
        ));
    }

    @GetMapping("/")
    public List<Author> getAuthors() {
        return authorService.getAllAuthors();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Author> getAuthor(@PathVariable Long id) {
        return ResponseEntity.of(authorService.getAuthorById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAuthor(@PathVariable Long id) {
        authorService.deleteAuthor(id);
        return ResponseEntity.ok().build();
    }
}
