package br.com.logitrack.tracking.service;

import br.com.logitrack.tracking.repository.*;
import br.com.logitrack.tracking.entity.TrackingEvent;
import java.time.Instant;
import java.util.*;
import org.springframework.web.client.RestClientException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrackingServiceTest {
    private final HistoryRepository history = mock();
    private final OrderAccess orders = mock();
    private final TrackingService service = new TrackingService(history, orders);
    private final UUID id = UUID.randomUUID();

    @Test
    void recordsAndReadsAfterAuthorization() {
        var event = new TrackingEvent(id, "CRIADO", 0, Instant.now());
        service.record(event);
        verify(history).save(event);
        when(history.find(id)).thenReturn(List.of(event));
        assertEquals(List.of(event), service.history(id, "token"));
        var sequence = inOrder(orders, history);
        sequence.verify(orders).check(id, "token");
        sequence.verify(history).find(id);
    }

    @Test
    void doesNotQueryDynamoWhenAccessIsDenied() {
        doThrow(new RestClientException("forbidden")).when(orders).check(id, "token");
        assertThrows(RestClientException.class, () -> service.history(id, "token"));
        verifyNoInteractions(history);
    }
}
