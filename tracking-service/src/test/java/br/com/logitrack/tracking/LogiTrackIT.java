package br.com.logitrack.tracking;

import com.fasterxml.jackson.databind.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.Map;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Executado explicitamente contra os cinco serviços do Compose com os usuários iniciais. */
class LogiTrackIT {
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    private JsonNode request(String method, String path, String token, Object body, int expected) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + path))
                .timeout(Duration.ofSeconds(10)).header("Content-Type", "application/json");
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        var data = body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body));
        var response = http.send(builder.method(method, data).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(expected, response.statusCode(), method + " " + path);
        return json.readTree(response.body());
    }

    private String login(String name) throws Exception {
        String password = System.getenv().getOrDefault("DEMO_PASSWORD", "LogiTrack123!");
        return request("POST", "8082/auth/login", null,
                Map.of("email", name + "@logitrack.test", "password", password), 200)
                .required("accessToken").asText();
    }

    private JsonNode await(String path, String token, Predicate<JsonNode> done) throws Exception {
        for (int attempt = 0; attempt < 60; attempt++) {
            JsonNode result = request("GET", path, token, null, 200);
            if (done.test(result)) {
                return result;
            }
            Thread.sleep(1000);
        }
        throw new AssertionError("Tempo excedido em " + path);
    }

    @Test
    void deliveryAndCancellation() throws Exception {
        String customer = login("cliente");
        String courier = login("entregador");
        String admin = login("admin");
        request("GET", "8081/users", null, null, 401);
        request("GET", "8081/users", customer, null, 403);
        request("GET", "8081/users", admin, null, 200);
        var address = Map.of("address", "Rua das Flores, 42");
        String id = request("POST", "8083/orders", customer, address, 201).required("id").asText();
        String path = "8083/orders/" + id;
        await("8084/deliveries", courier, items -> items.findValuesAsText("orderId").contains(id));
        request("GET", "8084/deliveries/" + id, courier, null, 200);
        request("PATCH", path + "/status", courier, Map.of("status", "ENTREGUE"), 409);
        for (String status : new String[]{"COLETADO", "EM_ROTA", "ENTREGUE"}) {
            var updated = request("PATCH", path + "/status", courier, Map.of("status", status), 200);
            assertEquals(status, updated.required("status").asText());
        }
        request("DELETE", path, customer, null, 409);
        var history = await("8085/tracking/" + id, customer, items -> items.size() == 4);
        assertEquals(java.util.List.of("CRIADO", "COLETADO", "EM_ROTA", "ENTREGUE"),
                history.findValuesAsText("status"));
        String other = request("POST", "8083/orders", customer, address, 201).required("id").asText();
        request("DELETE", "8083/orders/" + other, customer, null, 200);
        var cancelled = await("8085/tracking/" + other, customer, items -> items.size() == 2);
        assertEquals("CANCELADO", cancelled.get(1).required("status").asText());
    }
}
