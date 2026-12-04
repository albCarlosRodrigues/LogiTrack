package br.com.logitrack.order.dto;

import br.com.logitrack.order.entity.Order.Status;
import jakarta.validation.constraints.*;

public class Requests {
    public record Create(@NotBlank @Size(max=300) String address) {}
    public record Update(@NotNull Status status) {}
}
