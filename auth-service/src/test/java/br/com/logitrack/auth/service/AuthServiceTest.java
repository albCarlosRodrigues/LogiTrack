package br.com.logitrack.auth.service;

import br.com.logitrack.auth.config.JwtConfig;
import br.com.logitrack.auth.repository.UserDirectory;
import br.com.logitrack.auth.dto.Login;
import br.com.logitrack.auth.entity.Identity;
import br.com.logitrack.security.*;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.web.client.RestClientException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private final UserDirectory users = mock();
    private final String key = "x".repeat(40);
    private final Login login = new Login("client@example.org", "password1");

    @Test
    void signsSubjectRoleAndExpiration() throws Exception {
        when(users.verify(login)).thenReturn(new Identity(9, login.email(), "CLIENTE"));
        var session = new AuthService(users, new JwtConfig().jwtSigner(key)).login(login);
        assertEquals(new Actor(9, "CLIENTE"), new Tokens(key).verify(session.accessToken()));
        var claims = SignedJWT.parse(session.accessToken()).getJWTClaimsSet();
        assertEquals(3600000, claims.getExpirationTime().getTime() - claims.getIssueTime().getTime());
        assertThrows(IllegalArgumentException.class,
                () -> new Tokens("y".repeat(40)).verify(session.accessToken()));
    }

    @Test
    void refusesUnverifiedIdentity() throws Exception {
        when(users.verify(login)).thenThrow(new RestClientException("invalid"));
        var auth = new AuthService(users, new JwtConfig().jwtSigner(key));
        assertThrows(RestClientException.class, () -> auth.login(login));
    }
}
