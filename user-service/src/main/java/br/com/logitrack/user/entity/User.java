package br.com.logitrack.user.entity;

public record User(long id, String email, Role role) {
    public enum Role { ADMIN, CLIENTE, ENTREGADOR }
}
