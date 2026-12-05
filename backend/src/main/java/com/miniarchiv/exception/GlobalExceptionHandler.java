package com.miniarchiv.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException ex) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
            .map(f -> Map.of("field", f.getField(), "message", f.getDefaultMessage() != null ? f.getDefaultMessage() : "Ungültig"))
            .toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("status", 400, "errors", errors));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> responseStatus(ResponseStatusException ex) {
        int status = ex.getStatusCode().value();
        if (status == 400 && ex.getReason() != null && ex.getReason().contains("Datei")) {
            return ResponseEntity.status(400).body(Map.of("status", 400, "message", ex.getReason()));
        }
        if (status == 404) {
            return ResponseEntity.status(404).body(Map.of("status", 404, "message", "Dokument nicht gefunden"));
        }
        return ResponseEntity.status(status).body(Map.of("status", status, "message", ex.getReason() != null ? ex.getReason() : "Fehler"));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> tooLarge(MaxUploadSizeExceededException ex) {
        return ResponseEntity.status(400).body(Map.of("status", 400, "message", "Datei zu groß, max. 10 MB erlaubt"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> generic(Exception ex) {
        // Nie Stacktrace, nie 500 bei Validierung - nur generische Meldung
        return ResponseEntity.status(500).body(Map.of("status", 500, "message", "Interner Fehler, bitte später erneut versuchen"));
    }
}