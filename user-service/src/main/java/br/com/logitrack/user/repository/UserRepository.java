package br.com.logitrack.user.repository;

import br.com.logitrack.user.entity.User;
import br.com.logitrack.user.entity.User.Role;
import java.util.*;
import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    private final JdbcTemplate db;
    private final RowMapper<User> row = (r, i) -> new User(r.getLong("id"),
            r.getString("email"), Role.valueOf(r.getString("role")));

    public UserRepository(JdbcTemplate db) {
        this.db = db;
    }

    public record Credentials(User user, String hash) {}

    public Optional<Credentials> find(String email) {
        return db.query("SELECT * FROM users WHERE email = ?",
                (r, i) -> new Credentials(row.mapRow(r, i), r.getString("password_hash")), email)
                .stream().findFirst();
    }

    public User insert(String email, String hash, Role role) {
        return db.queryForObject("""
                INSERT INTO users(email, password_hash, role) VALUES (?, ?, ?)
                RETURNING id, email, role
                """, row, email, hash, role.name());
    }

    public List<User> list() {
        return db.query("SELECT id, email, role FROM users ORDER BY id", row);
    }

    public Optional<User> change(long id, Role role) {
        return db.query("UPDATE users SET role = ? WHERE id = ? RETURNING id, email, role",
                row, role.name(), id).stream().findFirst();
    }
}
