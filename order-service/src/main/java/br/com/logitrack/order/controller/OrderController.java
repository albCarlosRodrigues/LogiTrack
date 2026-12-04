package br.com.logitrack.order.controller;

import br.com.logitrack.order.dto.Requests.*;
import br.com.logitrack.order.entity.Order;
import br.com.logitrack.order.service.OrderService;
import br.com.logitrack.security.Actor;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN')")
    public Order create(@AuthenticationPrincipal Actor actor, @Valid @RequestBody Create body) {
        return orders.create(actor, body.address());
    }

    @GetMapping("/{id}")
    public Order get(@PathVariable UUID id, @AuthenticationPrincipal Actor actor,
                     @RequestHeader("Authorization") String token) {
        return orders.get(id, actor, token);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ENTREGADOR','ADMIN')")
    public Order update(@PathVariable UUID id, @AuthenticationPrincipal Actor actor,
                        @RequestHeader("Authorization") String token, @Valid @RequestBody Update body) {
        return orders.update(id, actor, token, body.status());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN')")
    public Order cancel(@PathVariable UUID id, @AuthenticationPrincipal Actor actor,
                        @RequestHeader("Authorization") String token) {
        return orders.update(id, actor, token, Order.Status.CANCELADO);
    }
}
