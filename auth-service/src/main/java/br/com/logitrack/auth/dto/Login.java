package br.com.logitrack.auth.dto;

import jakarta.validation.constraints.*;

public record Login(@NotBlank @Email String email, @NotBlank @Size(max=72) String password) {}
