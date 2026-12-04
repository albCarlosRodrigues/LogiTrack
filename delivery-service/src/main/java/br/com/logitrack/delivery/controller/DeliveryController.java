package br.com.logitrack.delivery.controller;

import br.com.logitrack.delivery.entity.Delivery;
import br.com.logitrack.delivery.service.DeliveryService;
import br.com.logitrack.security.Actor;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/deliveries")
public class DeliveryController {
    private final DeliveryService deliveries;

    public DeliveryController(DeliveryService deliveries) {
        this.deliveries = deliveries;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ENTREGADOR')")
    public Delivery get(@PathVariable UUID id, @AuthenticationPrincipal Actor actor) {
        return deliveries.get(id, actor);
    }

    @GetMapping
    @PreAuthorize("hasRole('ENTREGADOR')")
    public List<Delivery> mine(@AuthenticationPrincipal Actor actor) {
        return deliveries.mine(actor);
    }
}
