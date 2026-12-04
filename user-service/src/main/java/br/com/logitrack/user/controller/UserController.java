package br.com.logitrack.user.controller;

import br.com.logitrack.user.dto.Requests.*;
import br.com.logitrack.user.entity.User;
import br.com.logitrack.user.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {
    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public User create(@Valid @RequestBody Create request) {
        return users.create(request);
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> list() {
        return users.list();
    }

    @PatchMapping("/users/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public User change(@PathVariable long id, @Valid @RequestBody Change request) {
        return users.change(id, request.role());
    }

    @PostMapping("/internal/verify")
    public User verify(@Valid @RequestBody Login login) {
        return users.verify(login);
    }

    @GetMapping("/internal/couriers")
    public List<Long> couriers() {
        return users.couriers();
    }
}
