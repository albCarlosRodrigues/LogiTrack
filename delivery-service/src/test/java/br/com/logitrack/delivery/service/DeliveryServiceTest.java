package br.com.logitrack.delivery.service;

import br.com.logitrack.delivery.repository.*;
import br.com.logitrack.delivery.dto.OrderEvent;
import br.com.logitrack.delivery.entity.Delivery;
import br.com.logitrack.security.Actor;
import java.util.*;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DeliveryServiceTest {
    private final DeliveryRepository repo = mock();
    private final Couriers couriers = mock();
    private final DeliveryService service = new DeliveryService(repo, couriers);
    private final UUID id = UUID.randomUUID();

    @Test
    void assignsOnlyForCreatedAndCancels() {
        when(couriers.available()).thenReturn(new long[]{7});
        service.accept(new OrderEvent(id, "CRIADO"));
        service.accept(new OrderEvent(id, "COLETADO"));
        service.accept(new OrderEvent(id, "CANCELADO"));
        verify(repo).assign(new Delivery(id, 7));
        verify(repo).cancel(id);
        verifyNoMoreInteractions(repo);
    }

    @Test
    void missingCourierLetsKafkaRetry() {
        when(couriers.available()).thenReturn(new long[0]);
        assertThrows(IllegalStateException.class, () -> service.accept(new OrderEvent(id, "CRIADO")));
        verifyNoInteractions(repo);
    }

    @Test
    void rejectsUnassignedCourier() {
        when(repo.find(id)).thenReturn(Optional.of(new Delivery(id, 7)));
        assertEquals(403, assertThrows(ResponseStatusException.class,
                () -> service.get(id, new Actor(8, "ENTREGADOR"))).getStatusCode().value());
    }
}
