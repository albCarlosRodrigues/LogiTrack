package br.com.logitrack.security;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Instant;
import java.util.Set;

public class Tokens {
    private final MACVerifier verifier;

    public Tokens(String secret) throws JOSEException {
        verifier = new MACVerifier(secret.getBytes(StandardCharsets.UTF_8));
    }

    public Actor verify(String token) throws ParseException, JOSEException {
        SignedJWT jwt = SignedJWT.parse(token);
        if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm()) || !jwt.verify(verifier)) {
            throw new IllegalArgumentException();
        }
        var claims = jwt.getJWTClaimsSet();
        String role = claims.getStringClaim("role");
        if (!"logitrack".equals(claims.getIssuer()) || claims.getExpirationTime() == null
                || !claims.getExpirationTime().toInstant().isAfter(Instant.now())
                || role == null || !Set.of("ADMIN", "CLIENTE", "ENTREGADOR").contains(role)) {
            throw new IllegalArgumentException();
        }
        return new Actor(Long.parseLong(claims.getSubject()), role);
    }
}
