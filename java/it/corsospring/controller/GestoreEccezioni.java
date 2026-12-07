```java
package it.corsospring.controller;

import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GestoreEccezioni {

    private static final Logger logger =
            LoggerFactory.getLogger(GestoreEccezioni.class);

    public GestoreEccezioni() {
        System.out.println("GESTORE ECCEZIONI CARICATO");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> gestisciDatiNonValidi(IllegalArgumentException e) {
        logger.warn("Dati non validi: {}", e.getMessage());
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> gestisciElementoNonTrovato(NoSuchElementException e) {
        logger.warn("Elemento non trovato: {}", e.getMessage());
        return ResponseEntity.status(404).body(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> gestisciErroreGenerico(Exception e) {
        logger.error("Errore durante la richiesta REST", e);
        return ResponseEntity.internalServerError()
                .body("Errore interno del server");
    }
}
```