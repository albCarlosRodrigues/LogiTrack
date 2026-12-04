package br.com.logitrack.auth.repository;

import br.com.logitrack.auth.dto.Login;
import br.com.logitrack.auth.entity.Identity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;

@Repository
public class UserDirectory {
    private final RestClient client;

    public UserDirectory(@Value("${users.url}") String url, @Value("${internal.key}") String key) {
        client = RestClient.builder().baseUrl(url).defaultHeader("X-Service-Key", key).build();
    }

    public Identity verify(Login login) {
        return client.post().uri("/internal/verify").body(login).retrieve().body(Identity.class);
    }
}
