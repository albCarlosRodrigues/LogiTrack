package br.com.logitrack.tracking.dto;

import br.com.logitrack.tracking.entity.TrackingEvent;
import java.time.Instant;
import java.util.UUID;

public record TrackingEventResponse(UUID orderId, String status, int version, Instant occurredAt) {
    public static TrackingEventResponse from(TrackingEvent event) {
        return new TrackingEventResponse(event.orderId(), event.status(), event.version(), event.occurredAt());
    }
}
