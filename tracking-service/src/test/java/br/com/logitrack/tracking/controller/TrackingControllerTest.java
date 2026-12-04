package br.com.logitrack.tracking.controller;

import br.com.logitrack.tracking.entity.TrackingEvent;
import br.com.logitrack.tracking.service.TrackingService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = TrackingController.class, properties = "jwt.secret=12345678901234567890123456789012")
@AutoConfigureMockMvc(addFilters = false)
class TrackingControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean TrackingService service;

    @Test
    void returnsHistoryInOrderWithPublicFields() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.history(id, "Bearer test")).thenReturn(List.of(
                new TrackingEvent(id, "CRIADO", 0, Instant.EPOCH),
                new TrackingEvent(id, "COLETADO", 1, Instant.EPOCH.plusSeconds(20))));

        mvc.perform(get("/tracking/{id}", id).header("Authorization", "Bearer test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].orderId").value(id.toString()))
                .andExpect(jsonPath("$[0].status").value("CRIADO"))
                .andExpect(jsonPath("$[1].status").value("COLETADO"))
                .andExpect(jsonPath("$[1].version").value(1))
                .andExpect(jsonPath("$[1].occurredAt").value("1970-01-01T00:00:20Z"));
    }
}
