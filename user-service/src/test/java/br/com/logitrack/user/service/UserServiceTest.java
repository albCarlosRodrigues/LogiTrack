package br.com.logitrack.user.service;

import br.com.logitrack.user.repository.*;
import br.com.logitrack.user.dto.Requests.*;
import br.com.logitrack.user.entity.User;
import br.com.logitrack.user.entity.User.Role;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {
    private final UserRepository users = mock();
    private final UserService service = new UserService(users);

    @Test
    void storesOnlyHashAndChecksPassword() {
        User user = new User(4, "a@example.org", Role.CLIENTE);
        when(users.insert(eq(user.email()), anyString(), eq(user.role()))).thenAnswer(call -> {
            String hash = call.getArgument(1);
            assertNotEquals("password1", hash);
            when(users.find(user.email())).thenReturn(Optional.of(new UserRepository.Credentials(user, hash)));
            return user;
        });
        assertEquals(user, service.create(new Create("A@example.org", "password1", Role.CLIENTE)));
        assertEquals(user, service.verify(new Login(user.email(), "password1")));
        var error = assertThrows(ResponseStatusException.class,
                () -> service.verify(new Login(user.email(), "password2")));
        assertEquals(401, error.getStatusCode().value());
    }

    @Test
    void filtersCouriers() {
        when(users.list()).thenReturn(List.of(new User(1, "a", Role.ADMIN),
                new User(2, "b", Role.ENTREGADOR)));
        assertEquals(List.of(2L), service.couriers());
    }

    @Test
    void missingUserCannotChangeRole() {
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> service.change(99, Role.ADMIN)).getStatusCode().value());
    }
}
