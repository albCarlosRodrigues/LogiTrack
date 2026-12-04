package br.com.logitrack.tracking.repository;

import br.com.logitrack.tracking.config.LocalDynamo;
import br.com.logitrack.tracking.entity.TrackingEvent;
import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Repository;

@Repository
public class HistoryRepository {
    private static final String TABLE = "tracking";
    private final LocalDynamo dynamo;

    public HistoryRepository(LocalDynamo dynamo) {
        this.dynamo = dynamo;
    }

    public void save(TrackingEvent event) {
        dynamo.request("PutItem", Map.of("TableName", TABLE, "Item", Map.of(
                "orderId", Map.of("S", event.orderId().toString()),
                "version", Map.of("N", Integer.toString(event.version())),
                "status", Map.of("S", event.status()),
                "occurredAt", Map.of("S", event.occurredAt().toString()))));
    }

    public List<TrackingEvent> find(UUID id) {
        var response = dynamo.request("Query", Map.of("TableName", TABLE,
                "KeyConditionExpression", "orderId = :id",
                "ExpressionAttributeValues", Map.of(":id", Map.of("S", id.toString())),
                "ConsistentRead", true));
        List<TrackingEvent> events = new ArrayList<>();
        for (var item : response.required("Items")) {
            events.add(new TrackingEvent(id, item.at("/status/S").asText(),
                    item.at("/version/N").asInt(), Instant.parse(item.at("/occurredAt/S").asText())));
        }
        return events;
    }
}
