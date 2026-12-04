package br.com.logitrack.order.service;

import br.com.logitrack.order.repository.*;
import br.com.logitrack.order.entity.Order;
import static br.com.logitrack.order.entity.Order.Status.*;
import br.com.logitrack.security.Actor;
import java.util.*;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceTest {
    private final OrderRepository orders = mock();
    private final DeliveryClient deliveries = mock();
    private final OrderService service = new OrderService(orders, deliveries);
    private final Actor owner = new Actor(8, "CLIENTE");
    private final Actor courier = new Actor(2, "ENTREGADOR");
    private final Order order = service.create(owner, "Rua A, 15");

    @Test
    void followsAllStagesAndChecksAssignment() {
        assertEquals(CRIADO, order.status());
        Order current = order;
        for (var status : List.of(COLETADO, EM_ROTA, ENTREGUE)) {
            when(orders.find(order.id())).thenReturn(Optional.of(current));
            current = service.update(order.id(), courier, "token", status);
            assertEquals(status, current.status());
            verify(orders).save(current);
        }
        verify(deliveries, times(3)).check(order.id(), "token");
        assertEquals(3, current.version());
    }

    @Test
    void allowsOnlyFiveStatesAndFourTransitions() {
        int valid = 0;
        for (var from : values()) {
            for (var to : values()) {
                var source = new Order(order.id(), 8, "Rua A", from, 1);
                try {
                    source.transition(to);
                    valid++;
                } catch (ResponseStatusException ex) {
                    assertEquals(409, ex.getStatusCode().value());
                }
            }
        }
        assertEquals(4, valid);
    }

    @Test
    void ownerCancelsBeforePickup() {
        when(orders.find(order.id())).thenReturn(Optional.of(order));
        assertEquals(CANCELADO, service.update(order.id(), owner, "", CANCELADO).status());
        assertThrows(ResponseStatusException.class, () -> order.transition(COLETADO).transition(CANCELADO));
    }

    @Test
    void deniesOtherCustomerAndCourierCancellation() {
        when(orders.find(order.id())).thenReturn(Optional.of(order));
        assertEquals(403, assertThrows(ResponseStatusException.class,
                () -> service.get(order.id(), new Actor(9, "CLIENTE"), "")).getStatusCode().value());
        assertEquals(403, assertThrows(ResponseStatusException.class,
                () -> service.update(order.id(), courier, "", CANCELADO)).getStatusCode().value());
    }
}
