package br.com.logitrack.delivery.controller;

import br.com.logitrack.delivery.dto.OrderEvent;
import br.com.logitrack.delivery.service.DeliveryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderListener {
    private final DeliveryService deliveries;
    private final ObjectMapper mapper;

    public OrderListener(DeliveryService deliveries, ObjectMapper mapper) {
        this.deliveries = deliveries;
        this.mapper = mapper;
    }

    @KafkaListener(topics = {"order-created", "order-status"}, groupId = "delivery")
    public void receive(String message) throws Exception {
        deliveries.accept(mapper.readValue(message, OrderEvent.class));
    }
}
