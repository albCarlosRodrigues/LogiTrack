package br.com.logitrack.order.entity;

import java.util.UUID;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.CONFLICT;

public record Order(UUID id, long customerId, String address, Status status, int version) {
    public enum Status { CRIADO, COLETADO, EM_ROTA, ENTREGUE, CANCELADO }

    public Order transition(Status next) {
        boolean allowed = switch (status) {
            case CRIADO -> next == Status.COLETADO || next == Status.CANCELADO;
            case COLETADO -> next == Status.EM_ROTA;
            case EM_ROTA -> next == Status.ENTREGUE;
            case ENTREGUE, CANCELADO -> false;
        };
        if (!allowed) {
            throw new ResponseStatusException(CONFLICT, "Transição inválida");
        }
        return new Order(id, customerId, address, next, version + 1);
    }
}
