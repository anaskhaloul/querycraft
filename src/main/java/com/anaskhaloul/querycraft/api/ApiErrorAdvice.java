package com.anaskhaloul.querycraft.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiErrorAdvice {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> invalidInput(MethodArgumentNotValidException exception){return error(HttpStatus.BAD_REQUEST,"Query is required and must be under 12,000 characters.");}
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String,Object>> expected(ResponseStatusException exception){return error(HttpStatus.valueOf(exception.getStatus().value()),exception.getReason());}
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> unexpected(Exception exception){return error(HttpStatus.INTERNAL_SERVER_ERROR,"The request could not be completed.");}
    private ResponseEntity<Map<String,Object>> error(HttpStatus status,String message){Map<String,Object> body=new LinkedHashMap<>();body.put("status",status.value());body.put("error",status.getReasonPhrase());body.put("message",message);return ResponseEntity.status(status).body(body);}
}
