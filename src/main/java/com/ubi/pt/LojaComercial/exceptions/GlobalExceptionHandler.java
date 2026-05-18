package com.ubi.pt.LojaComercial.exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

//classe que lida com erros de RestControllers
@RestControllerAdvice
public class GlobalExceptionHandler {

    // se disparar erro de validacao de DTO é este o metodo que chama
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // criar o mapa que vai conter o json a retornar
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            // mensagem de erro que esta no dto
            String errorMessage = error.getDefaultMessage();

            errors.put(fieldName, errorMessage);
        });

        // mandar todos os erros de volta ao frontend
        return ResponseEntity.badRequest().body(errors);
    }

    // se desparar runtimeexception isto que resolve
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeExceptions(RuntimeException ex) {
        Map<String, Object> response = new HashMap<>();

        response.put("success", false);
        response.put("message", ex.getMessage());

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgumentExceptions(IllegalArgumentException ex) {
        Map<String, String> response = new HashMap<>();

        response.put("error", ex.getMessage());

        return ResponseEntity.badRequest().body(response);
    }
}
