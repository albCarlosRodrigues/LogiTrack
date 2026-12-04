package br.com.logitrack.order.repository;

import br.com.logitrack.order.entity.Order;
import br.com.logitrack.order.entity.Order.Status;
import java.util.*;
import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.CONFLICT;

@Repository
public class OrderRepository {
    private final JdbcTemplate db;

    public OrderRepository(JdbcTemplate db) {
        this.db = db;
    }

    public Optional<Order> find(UUID id) {
        return db.query("SELECT * FROM orders WHERE id = ?", (r, i) ->
                new Order(id, r.getLong("customer_id"), r.getString("address"),
                        Status.valueOf(r.getString("status")), r.getInt("version")), id)
                .stream().findFirst();
    }

    public void save(Order order) {
        if (order.version() == 0) {
            db.update("INSERT INTO orders(id, customer_id, address, status, version) VALUES (?,?,?,?,?)",
                    order.id(), order.customerId(), order.address(), order.status().name(), 0);
        } else {
            int changed = db.update("""
                    UPDATE orders SET status = ?, version = ? WHERE id = ? AND version = ?
                    """, order.status().name(), order.version(), order.id(), order.version() - 1);
            if (changed == 0) {
                throw new ResponseStatusException(CONFLICT, "Pedido alterado simultaneamente");
            }
        }
        db.update("INSERT INTO outbox(order_id, status, version) VALUES (?,?,?)",
                order.id(), order.status().name(), order.version());
    }
}
