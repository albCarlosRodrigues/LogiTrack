package br.com.logitrack.auth.config;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.MACSigner;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class JwtConfig {
    @Bean
    public JWSSigner jwtSigner(@Value("${jwt.secret}") String secret) throws JOSEException {
        return new MACSigner(secret.getBytes(StandardCharsets.UTF_8));
    }
}
