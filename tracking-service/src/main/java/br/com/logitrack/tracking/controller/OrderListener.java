package br.com.logitrack.tracking.controller;

import br.com.logitrack.tracking.entity.TrackingEvent;
import br.com.logitrack.tracking.service.TrackingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderListener {
    private final TrackingService tracking;
    private final ObjectMapper mapper;

    public OrderListener(TrackingService tracking, ObjectMapper mapper) {
        this.tracking = tracking;
        this.mapper = mapper;
    }

    @KafkaListener(topics = {"order-created", "order-status"}, groupId = "tracking")
    public void receive(String message) throws Exception {
        tracking.record(mapper.readValue(message, TrackingEvent.class));
    }
}
