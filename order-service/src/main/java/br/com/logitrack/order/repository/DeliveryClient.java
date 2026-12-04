package br.com.logitrack.order.repository;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DeliveryClient {
    private final RestClient client;

    public DeliveryClient(@Value("${delivery.url}") String url) {
        client = RestClient.create(url);
    }

    public void check(UUID id, String token) {
        client.get().uri("/deliveries/{id}", id).header("Authorization", token)
                .retrieve().toBodilessEntity();
    }
}
