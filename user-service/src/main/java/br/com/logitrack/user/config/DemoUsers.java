package br.com.logitrack.user.config;

import br.com.logitrack.user.dto.Requests.Create;
import br.com.logitrack.user.entity.User.Role;
import br.com.logitrack.user.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;

@Configuration
public class DemoUsers {
    @Bean
    ApplicationRunner seed(UserService users, @Value("${demo.password}") String password) {
        return args -> {
            if (users.list().isEmpty()) {
                for (Role role : Role.values()) {
                    users.create(new Create(role.name().toLowerCase(java.util.Locale.ROOT)
                            + "@logitrack.test", password, role));
                }
            }
        };
    }
}
