package br.com.logitrack.auth.config;

import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.KeyLengthException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class JwtConfigTest {
    private final ApplicationContextRunner context = new ApplicationContextRunner()
            .withUserConfiguration(JwtConfig.class);

    @Test
    void configuresSignerFromSecret() {
        context.withPropertyValues("jwt.secret=" + "x".repeat(32))
                .run(app -> assertThat(app).hasSingleBean(JWSSigner.class));
    }

    @Test
    void rejectsShortKeyAtStartup() {
        context.withPropertyValues("jwt.secret=short")
                .run(app -> assertThat(app.getStartupFailure()).hasRootCauseInstanceOf(KeyLengthException.class));
    }
}
