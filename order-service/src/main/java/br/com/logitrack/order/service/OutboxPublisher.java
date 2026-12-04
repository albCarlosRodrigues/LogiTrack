package br.com.logitrack.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxPublisher {
    private final JdbcTemplate db;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    public OutboxPublisher(JdbcTemplate db, KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.db = db;
        this.kafka = kafka;
        this.json = json;
    }

    record Event(UUID orderId, String status, int version, String occurredAt) {}

    @Scheduled(fixedDelay = 500)
    @Transactional(rollbackFor = Exception.class)
    public void publish() throws Exception {
        var pending = db.query("SELECT * FROM outbox ORDER BY id LIMIT 25 FOR UPDATE",
                (r, i) -> new Event(r.getObject("order_id", UUID.class), r.getString("status"),
                        r.getInt("version"), r.getTimestamp("occurred_at").toInstant().toString()));
        for (Event event : pending) {
            String topic = event.version() == 0 ? "order-created" : "order-status";
            kafka.send(topic, event.orderId().toString(), json.writeValueAsString(event))
                    .get(10, TimeUnit.SECONDS);
            db.update("DELETE FROM outbox WHERE order_id = ? AND version = ?",
                    event.orderId(), event.version());
        }
    }
}
