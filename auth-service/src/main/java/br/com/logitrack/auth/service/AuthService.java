package br.com.logitrack.auth.service;

import br.com.logitrack.auth.dto.Login;
import br.com.logitrack.auth.repository.UserDirectory;
import com.nimbusds.jose.*;
import com.nimbusds.jwt.*;
import java.time.Instant;
import java.util.Date;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserDirectory users;
    private final JWSSigner signer;

    public AuthService(UserDirectory users, JWSSigner signer) {
        this.users = users;
        this.signer = signer;
    }

    public record Session(String accessToken, String tokenType, int expiresIn) {}

    public Session login(Login request) throws JOSEException {
        var user = users.verify(request);
        var now = Instant.now();
        var claims = new JWTClaimsSet.Builder().issuer("logitrack").subject(Long.toString(user.id()))
                .claim("role", user.role()).issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(3600))).build();
        var token = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        token.sign(signer);
        return new Session(token.serialize(), "Bearer", 3600);
    }
}
