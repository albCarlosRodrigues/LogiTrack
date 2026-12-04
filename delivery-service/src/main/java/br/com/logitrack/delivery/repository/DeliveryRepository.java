package br.com.logitrack.delivery.repository;

import br.com.logitrack.delivery.entity.Delivery;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DeliveryRepository {
    private final JdbcTemplate db;

    public DeliveryRepository(JdbcTemplate db) {
        this.db = db;
    }

    public void assign(Delivery delivery) {
        db.update("""
                INSERT INTO deliveries(order_id, courier_id) VALUES (?, ?)
                ON CONFLICT (order_id) DO NOTHING
                """, delivery.orderId(), delivery.courierId());
    }

    public void cancel(UUID id) {
        db.update("""
                INSERT INTO deliveries(order_id, cancelled) VALUES (?, true)
                ON CONFLICT (order_id) DO UPDATE SET cancelled = true
                """, id);
    }

    public Optional<Delivery> find(UUID id) {
        return db.query("SELECT courier_id FROM deliveries WHERE order_id = ? AND NOT cancelled",
                (r, i) -> new Delivery(id, r.getLong(1)), id).stream().findFirst();
    }

    public List<Delivery> byCourier(long courier) {
        return db.query("SELECT order_id FROM deliveries WHERE courier_id = ? AND NOT cancelled",
                (r, i) -> new Delivery(r.getObject(1, UUID.class), courier), courier);
    }
}
