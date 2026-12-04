package br.com.logitrack.security;

public record Actor(long id, String role) {
    public boolean admin() {
        return role.equals("ADMIN");
    }
}
