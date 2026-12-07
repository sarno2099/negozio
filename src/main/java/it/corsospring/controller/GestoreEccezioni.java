
package it.corsospring.controller;

import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

@RestControllerAdvice
public class GestoreEccezioni {

    private static final Logger logger =
            LoggerFactory.getLogger(GestoreEccezioni.class);

    // 400 - Richiesta non valida
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> gestisciDatiNonValidi(
            IllegalArgumentException e) {

        logger.warn("Dati non validi: {}", e.getMessage());

        return ResponseEntity.badRequest().body(e.getMessage());
    }

    // 400 - JSON non valido o malformato
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> gestisciJsonNonValido(
            HttpMessageNotReadableException e) {

        logger.warn("JSON non valido", e);

        return ResponseEntity.badRequest()
                .body("Il formato dei dati inviati non è valido");
    }

    // 400 - Parametro di tipo errato
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<String> gestisciTipoErrato(
            MethodArgumentTypeMismatchException e) {

        logger.warn("Tipo di parametro non valido: {}", e.getName());

        return ResponseEntity.badRequest()
                .body("Il parametro " + e.getName() + " ha un formato non valido");
    }

    // 400 - Parametro obbligatorio mancante
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<String> gestisciParametroMancante(
            MissingServletRequestParameterException e) {

        return ResponseEntity.badRequest()
                .body("Parametro obbligatorio mancante: " + e.getParameterName());
    }

    // 400 - Errori di validazione
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> gestisciValidazione(
            MethodArgumentNotValidException e) {

        logger.warn("Errore di validazione: {}", e.getMessage());

        String messaggio = e.getBindingResult()
                .getFieldErrors()
                .get(0)
                .getDefaultMessage();

        return ResponseEntity.badRequest().body(messaggio);
    }

    // 404 - Elemento non trovato
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> gestisciElementoNonTrovato(
            NoSuchElementException e) {

        logger.warn("Elemento non trovato: {}", e.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    // 404 - Endpoint inesistente
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<String> gestisciEndpointNonTrovato(
            NoHandlerFoundException e) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Endpoint non trovato");
    }

    // 405 - Metodo HTTP non consentito
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<String> gestisciMetodoNonConsentito(
            HttpRequestMethodNotSupportedException e) {

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body("Metodo HTTP non consentito");
    }

    // 409 - Conflitto
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> gestisciConflitto(
            IllegalStateException e) {

        logger.warn("Conflitto: {}", e.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(e.getMessage());
    }

    // 409 - Violazione dei vincoli del database
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> gestisciIntegritaDatabase(
            DataIntegrityViolationException e) {

        logger.error("Violazione integrità database", e);

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Operazione non consentita: violazione dei vincoli del database");
    }

    // 500 - Errore di accesso al database
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<String> gestisciErroreDatabase(
            DataAccessException e) {

        logger.error("Errore di accesso al database", e);

        return ResponseEntity.internalServerError()
                .body("Errore durante l'accesso al database");
    }

    // 500 - Qualsiasi altra eccezione non gestita
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> gestisciErroreGenerico(
            Exception e) {

        logger.error("Errore imprevisto durante la richiesta REST", e);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Errore interno del server");
    }
}
