package fr.info.orleans.projetinfo.game.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<Map<String, String>> introuvable(RuntimeException e) {
        return reponse(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler(ActionInterditeException.class)
    public ResponseEntity<Map<String, String>> interdite(RuntimeException e) {
        return reponse(HttpStatus.FORBIDDEN, e);
    }

    @ExceptionHandler(ConflitException.class)
    public ResponseEntity<Map<String, String>> conflit(RuntimeException e) {
        return reponse(HttpStatus.CONFLICT, e);
    }

    @ExceptionHandler(RequeteInvalideException.class)
    public ResponseEntity<Map<String, String>> invalide(RuntimeException e) {
        return reponse(HttpStatus.BAD_REQUEST, e);
    }

    private ResponseEntity<Map<String, String>> reponse(HttpStatus statut, RuntimeException e) {
        return ResponseEntity.status(statut).body(Map.of("message", e.getMessage()));
    }
}