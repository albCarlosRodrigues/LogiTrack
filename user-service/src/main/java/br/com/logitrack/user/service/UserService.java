package br.com.logitrack.user.service;

import br.com.logitrack.user.dto.Requests.*;
import br.com.logitrack.user.entity.User;
import br.com.logitrack.user.entity.User.Role;
import br.com.logitrack.user.repository.UserRepository;
import java.util.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class UserService {
    private final UserRepository users;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserRepository users) {
        this.users = users;
    }

    public User create(Create request) {
        if (request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(BAD_REQUEST, "Senha excede 72 bytes");
        }
        try {
            return users.insert(request.email().toLowerCase(Locale.ROOT),
                    encoder.encode(request.password()), request.role());
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(CONFLICT, "E-mail já cadastrado");
        }
    }

    public User verify(Login login) {
        return users.find(login.email().toLowerCase(Locale.ROOT))
                .filter(c -> encoder.matches(login.password(), c.hash()))
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED)).user();
    }

    public List<User> list() {
        return users.list();
    }

    public List<Long> couriers() {
        return list().stream().filter(u -> u.role() == Role.ENTREGADOR).map(User::id).toList();
    }

    public User change(long id, Role role) {
        return users.change(id, role).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }
}
