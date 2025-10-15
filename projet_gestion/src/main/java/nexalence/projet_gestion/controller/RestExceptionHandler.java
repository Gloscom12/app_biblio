package nexalence.projet_gestion.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class RestExceptionHandler {
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<String> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        StringBuilder sb = new StringBuilder();
        sb.append("La méthode ").append(ex.getMethod()).append(" n’est pas autorisée. ");
        if (ex.getSupportedMethods() != null) {
            sb.append("Méthodes supportées : ").append(String.join(", ", ex.getSupportedMethods()));
        }
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(sb.toString());
    }
}
