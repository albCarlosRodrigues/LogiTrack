package br.com.logitrack.delivery.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class Couriers {
    private final RestClient client;

    public Couriers(@Value("${users.url}") String url, @Value("${internal.key}") String key) {
        client = RestClient.builder().baseUrl(url).defaultHeader("X-Service-Key", key).build();
    }

    public long[] available() {
        return client.get().uri("/internal/couriers").retrieve().body(long[].class);
    }
}
