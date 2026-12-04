package br.com.logitrack.delivery.entity;

import java.util.UUID;

public record Delivery(UUID orderId, long courierId) {}
