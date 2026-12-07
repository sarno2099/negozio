
package it.corsospring.exception;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GestioneEccezioni {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> gestisciErrore(IllegalArgumentException e) {

        Map<String, String> errore = new HashMap<>();
        errore.put("message", e.getMessage());

        return ResponseEntity.badRequest().body(errore);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> gestisciNonTrovato(NoSuchElementException e) {

        Map<String, String> errore = new HashMap<>();
        errore.put("message", e.getMessage());

        return ResponseEntity.status(404).body(errore);
    }
}
