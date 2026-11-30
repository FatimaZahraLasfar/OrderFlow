package org.fzl.customerservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(
        @NotBlank String name, @NotBlank String address,
        @Email @NotBlank String email, @NotBlank String phone) {}
