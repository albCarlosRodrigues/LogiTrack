package br.com.logitrack.tracking.entity;

import java.time.Instant;
import java.util.UUID;

public record TrackingEvent(UUID orderId, String status, int version, Instant occurredAt) {}
