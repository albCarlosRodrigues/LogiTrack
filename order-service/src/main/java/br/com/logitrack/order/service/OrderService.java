package br.com.logitrack.order.service;

import br.com.logitrack.order.entity.Order;
import br.com.logitrack.order.entity.Order.Status;
import br.com.logitrack.order.repository.*;
import br.com.logitrack.security.Actor;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final DeliveryClient deliveries;

    public OrderService(OrderRepository orders, DeliveryClient deliveries) {
        this.orders = orders;
        this.deliveries = deliveries;
    }

    @Transactional
    public Order create(Actor actor, String address) {
        Order order = new Order(UUID.randomUUID(), actor.id(), address, Status.CRIADO, 0);
        orders.save(order);
        return order;
    }

    public Order get(UUID id, Actor actor, String token) {
        Order order = orders.find(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        if (actor.role().equals("ENTREGADOR")) {
            deliveries.check(id, token);
        } else if (!actor.admin() && actor.id() != order.customerId()) {
            throw new ResponseStatusException(FORBIDDEN);
        }
        return order;
    }

    @Transactional
    public Order update(UUID id, Actor actor, String token, Status next) {
        if (next == Status.CANCELADO && actor.role().equals("ENTREGADOR")) {
            throw new ResponseStatusException(FORBIDDEN);
        }
        Order result = get(id, actor, token).transition(next);
        orders.save(result);
        return result;
    }
}
