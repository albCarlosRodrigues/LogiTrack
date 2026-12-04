package br.com.logitrack.tracking.repository;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OrderAccess {
    private final RestClient client;

    public OrderAccess(@Value("${orders.url}") String url) {
        client = RestClient.create(url);
    }

    public void check(UUID id, String authorization) {
        client.get().uri("/orders/{id}", id).header("Authorization", authorization)
                .retrieve().toBodilessEntity();
    }
}
