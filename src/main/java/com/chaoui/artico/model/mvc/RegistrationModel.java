package com.chaoui.artico.model.mvc;

import com.chaoui.artico.validation.password.AppPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationModel {
    @NotBlank
    @Size(min = 6, message = "Username must be at least {min} characters long")
    private String username;
    @NotBlank
    @Size(min = 3, message = "Full name must be at least {min} characters long")
    private String fullName;
    @NotBlank
    @Email
    private String email;
    @NotBlank
    @AppPassword(
        message = """
            Password must be between {min} and {max} characters long,
            and one special character "{specialCharacters}"
            """,
        min = 9,
        max = 50,
        requireUppercase = false,
        requireSpecialCharacters = true,
        specialCharacters = "@#[^")
    private String password;
}
