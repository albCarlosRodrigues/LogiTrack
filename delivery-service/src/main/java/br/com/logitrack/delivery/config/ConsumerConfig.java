package br.com.logitrack.delivery.config;

import org.springframework.context.annotation.*;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class ConsumerConfig {
    @Bean
    DefaultErrorHandler retry() {
        return new DefaultErrorHandler(new FixedBackOff(3000, FixedBackOff.UNLIMITED_ATTEMPTS));
    }
}
