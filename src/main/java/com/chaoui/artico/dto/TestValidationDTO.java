package com.chaoui.artico.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TestValidationDTO {

    @NotNull(message = "Id must not be null")
    private Long id;
    @Email(message = "Email is not valid")
    private String email;
    @NotNull
    @Min(value = 100, message = "Amount must be greater than {value}")
    private BigDecimal amount;
    @Max(value = 20, message = "Discount percent must be less than {value}%")
    private Float discountPercent;
    @NotNull
    @FutureOrPresent
    private LocalDateTime createdAt;

    /*
    * Valid example:
    * {
    *   "id": 56465,
    *   "email": "yc@mail.com",
    *   "amount": 101,
    *   "discountPercent": 19,
    *   "createdAt": "2026-08-28T12:57:00"
    * }
    * */
}
