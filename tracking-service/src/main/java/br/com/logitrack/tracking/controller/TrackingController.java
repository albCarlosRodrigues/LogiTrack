package br.com.logitrack.tracking.controller;

import br.com.logitrack.tracking.entity.TrackingEvent;
import br.com.logitrack.tracking.service.TrackingService;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class TrackingController {
    private final TrackingService tracking;

    public TrackingController(TrackingService tracking) {
        this.tracking = tracking;
    }

    @GetMapping("/tracking/{id}")
    public List<TrackingEvent> history(@PathVariable UUID id,
                                       @RequestHeader("Authorization") String token) {
        return tracking.history(id, token);
    }
}
