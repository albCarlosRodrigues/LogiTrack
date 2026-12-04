package br.com.logitrack.user.dto;

import br.com.logitrack.user.entity.User.Role;
import jakarta.validation.constraints.*;

public class Requests {
    public record Login(@NotBlank @Email String email, @NotBlank @Size(max=72) String password) {}
    public record Create(@NotBlank @Email @Size(max=254) String email,
                         @NotBlank @Size(min=8, max=72) String password, @NotNull Role role) {}
    public record Change(@NotNull Role role) {}
}
