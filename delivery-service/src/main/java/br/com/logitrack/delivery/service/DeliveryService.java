package br.com.logitrack.delivery.service;

import br.com.logitrack.delivery.dto.OrderEvent;
import br.com.logitrack.delivery.entity.Delivery;
import br.com.logitrack.delivery.repository.*;
import br.com.logitrack.security.Actor;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class DeliveryService {
    private final DeliveryRepository store;
    private final Couriers couriers;

    public DeliveryService(DeliveryRepository store, Couriers couriers) {
        this.store = store;
        this.couriers = couriers;
    }

    public void accept(OrderEvent event) {
        if ("CANCELADO".equals(event.status())) {
            store.cancel(event.orderId());
        } else if ("CRIADO".equals(event.status())) {
            long[] ids = couriers.available();
            if (ids.length == 0) {
                throw new IllegalStateException("Nenhum entregador cadastrado");
            }
            int index = Math.floorMod(event.orderId().hashCode(), ids.length);
            store.assign(new Delivery(event.orderId(), ids[index]));
        }
    }

    public Delivery get(UUID id, Actor actor) {
        Delivery delivery = store.find(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        if (!actor.admin() && actor.id() != delivery.courierId()) {
            throw new ResponseStatusException(FORBIDDEN);
        }
        return delivery;
    }

    public List<Delivery> mine(Actor actor) {
        return store.byCourier(actor.id());
    }
}
