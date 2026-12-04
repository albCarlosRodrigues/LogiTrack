package br.com.logitrack.order.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.*;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class Topics {
    @Bean
    NewTopic created() {
        return TopicBuilder.name("order-created").partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic status() {
        return TopicBuilder.name("order-status").partitions(1).replicas(1).build();
    }
}
