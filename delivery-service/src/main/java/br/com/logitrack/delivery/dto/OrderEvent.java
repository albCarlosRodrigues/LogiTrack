package br.com.logitrack.delivery.dto;

import java.util.UUID;

public record OrderEvent(UUID orderId, String status) {}
