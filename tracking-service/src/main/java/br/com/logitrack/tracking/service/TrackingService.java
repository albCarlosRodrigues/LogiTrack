package br.com.logitrack.tracking.service;

import br.com.logitrack.tracking.entity.TrackingEvent;
import br.com.logitrack.tracking.repository.*;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class TrackingService {
    private final HistoryRepository history;
    private final OrderAccess orders;

    public TrackingService(HistoryRepository history, OrderAccess orders) {
        this.history = history;
        this.orders = orders;
    }

    public void record(TrackingEvent event) {
        history.save(event);
    }

    public List<TrackingEvent> history(UUID id, String authorization) {
        orders.check(id, authorization);
        return history.find(id);
    }
}
