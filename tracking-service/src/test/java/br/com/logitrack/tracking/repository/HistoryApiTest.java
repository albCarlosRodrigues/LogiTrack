package br.com.logitrack.tracking.repository;

import br.com.logitrack.tracking.config.LocalDynamo;
import br.com.logitrack.tracking.entity.TrackingEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class HistoryApiTest {
    @Test
    void usesOrderPartitionAndNumericVersionForDynamo() {
        RestClient.Builder builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var db = new HistoryRepository(new LocalDynamo(URI.create("http://localhost:4566"),
                builder, new ObjectMapper()));
        UUID id = UUID.randomUUID();
        var event = new TrackingEvent(id, "COLETADO", 1, Instant.EPOCH);
        var dynamoJson = MediaType.parseMediaType("application/x-amz-json-1.0");
        server.expect(requestTo("http://localhost:4566/"))
                .andExpect(header("X-Amz-Target", "DynamoDB_20120810.PutItem"))
                .andExpect(jsonPath("$.Item.orderId.S").value(id.toString()))
                .andExpect(jsonPath("$.Item.version.N").value("1"))
                .andRespond(withSuccess("{}", dynamoJson));
        server.expect(header("X-Amz-Target", "DynamoDB_20120810.Query"))
                .andExpect(jsonPath("$.KeyConditionExpression").value("orderId = :id"))
                .andRespond(withSuccess("""
                        {"Items":[{"version":{"N":"1"},"status":{"S":"COLETADO"},
                        "occurredAt":{"S":"1970-01-01T00:00:00Z"}}]}
                        """, dynamoJson));
        db.save(event);
        assertEquals(List.of(event), db.find(id));
        server.verify();
    }
}
