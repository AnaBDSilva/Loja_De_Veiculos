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
public class GlobalExcceptionHandler {
    
    //se disparar erro de validacao de DTO é este o metodo que chama
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex){
        //criar o mapa que vai conter o json a retornar
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach((error) ->{
            String fieldName = ((FieldError) error).getField();
            //mensagem de erro que esta no dto
            String errorMessage = error.getDefaultMessage();          
            
            errors.put(fieldName, errorMessage);
        });

        //mandar todos os erros de volta ao frontend
        return ResponseEntity.badRequest().body(errors);
    }
}
