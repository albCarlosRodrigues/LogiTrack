package br.com.logitrack.security;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;

@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler(RestClientResponseException.class)
    ResponseEntity<Void> remote(RestClientResponseException e) {
        return ResponseEntity.status(e.getStatusCode()).build();
    }

    @ExceptionHandler(ResourceAccessException.class)
    ResponseEntity<Void> unavailable() {
        return ResponseEntity.status(503).build();
    }
}
