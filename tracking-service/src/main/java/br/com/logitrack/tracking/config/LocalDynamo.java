package br.com.logitrack.tracking.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.security.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import static java.nio.charset.StandardCharsets.UTF_8;

/** Cliente JSON do DynamoDB para o emulador local, com credenciais fictícias test/test. */
@Component
public class LocalDynamo {
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);
    private final URI endpoint;
    private final RestClient client;
    private final ObjectMapper mapper;

    public LocalDynamo(@Value("${dynamo.url}") URI endpoint, RestClient.Builder builder, ObjectMapper mapper) {
        this.endpoint = endpoint.resolve("/");
        this.client = builder.build();
        this.mapper = mapper;
    }

    public JsonNode request(String operation, Map<String, ?> data) {
        try {
            String target = "DynamoDB_20120810." + operation;
            String time = TIME.format(Instant.now());
            byte[] body = mapper.writeValueAsBytes(data);
            return mapper.readTree(client.post().uri(endpoint)
                    .header("Content-Type", "application/x-amz-json-1.0")
                    .header("X-Amz-Target", target).header("X-Amz-Date", time)
                    .header("Authorization", signature(time, target, body))
                    .body(body).retrieve().body(byte[].class));
        } catch (GeneralSecurityException | java.io.IOException e) {
            throw new IllegalStateException("Falha ao preparar chamada local", e);
        }
    }

    private String signature(String time, String target, byte[] body) throws GeneralSecurityException {
        String day = time.substring(0, 8);
        String scope = day + "/us-east-1/dynamodb/aws4_request";
        String signed = "host;x-amz-date;x-amz-target";
        String canonical = "POST\n/\n\nhost:" + endpoint.getAuthority() + "\nx-amz-date:" + time
                + "\nx-amz-target:" + target + "\n\n" + signed + "\n" + sha256(body);
        String input = "AWS4-HMAC-SHA256\n" + time + "\n" + scope + "\n" + sha256(canonical.getBytes(UTF_8));
        byte[] key = "AWS4test".getBytes(UTF_8);
        for (String part : scope.split("/")) {
            key = hmac(key, part);
        }
        return "AWS4-HMAC-SHA256 Credential=test/" + scope + ", SignedHeaders=" + signed
                + ", Signature=" + HexFormat.of().formatHex(hmac(key, input));
    }

    private static String sha256(byte[] value) throws GeneralSecurityException {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value));
    }

    private static byte[] hmac(byte[] key, String value) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(value.getBytes(UTF_8));
    }
}
