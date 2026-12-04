package br.com.logitrack.order.controller;

import br.com.logitrack.order.entity.Order;
import br.com.logitrack.order.repository.*;
import br.com.logitrack.order.service.OrderService;
import br.com.logitrack.security.SecurityConfig;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = OrderController.class, properties = "jwt.secret=12345678901234567890123456789012")
@Import({SecurityConfig.class, OrderService.class})
class OrderApiTest {
    @Autowired MockMvc mvc;
    @MockitoBean OrderRepository orders;
    @MockitoBean DeliveryClient deliveries;

    private String bearer(String role, long lifetime) throws Exception {
        var jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256),
                new JWTClaimsSet.Builder().issuer("logitrack").subject("7").claim("role", role)
                        .expirationTime(new Date(System.currentTimeMillis() + lifetime)).build());
        jwt.sign(new MACSigner("12345678901234567890123456789012"));
        return "Bearer " + jwt.serialize();
    }

    @Test
    void exposesSwaggerAndContractWithoutAuthentication() throws Exception {
        mvc.perform(get("/swagger-ui.html")).andExpect(status().isOk());
        mvc.perform(get("/openapi.json")).andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").value("3.0.3"));
        mvc.perform(get("/webjars/swagger-ui/5.32.11/swagger-ui-bundle.js")).andExpect(status().isOk());
    }

    @Test
    void missingMalformedAndExpiredTokensReturn401() throws Exception {
        var path = "/orders/" + UUID.randomUUID();
        mvc.perform(get(path)).andExpect(status().isUnauthorized());
        mvc.perform(get(path).header("Authorization", "Bearer invalid")).andExpect(status().isUnauthorized());
        mvc.perform(get(path).header("Authorization", bearer("CLIENTE", -5000)))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(orders);
    }

    @Test
    void customerCannotAdvanceOrder() throws Exception {
        mvc.perform(patch("/orders/{id}/status", UUID.randomUUID())
                .header("Authorization", bearer("CLIENTE", 60000))
                .contentType("application/json").content("{\"status\":\"COLETADO\"}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(orders);
    }

    @Test
    void createsUsingIdentityFromToken() throws Exception {
        mvc.perform(post("/orders").header("Authorization", bearer("CLIENTE", 60000))
                .contentType("application/json").content("{\"address\":\"Rua A\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.customerId").value(7))
                .andExpect(jsonPath("$.status").value("CRIADO"));
        verify(orders).save(any(Order.class));
    }

    @Test
    void rejectsSkippedStage() throws Exception {
        var id = UUID.randomUUID();
        when(orders.find(id)).thenReturn(Optional.of(new Order(id, 7, "Rua A", Order.Status.CRIADO, 0)));
        mvc.perform(patch("/orders/{id}/status", id).header("Authorization", bearer("ADMIN", 60000))
                .contentType("application/json").content("{\"status\":\"ENTREGUE\"}"))
                .andExpect(status().isConflict());
        verify(orders, never()).save(any());
    }
}
