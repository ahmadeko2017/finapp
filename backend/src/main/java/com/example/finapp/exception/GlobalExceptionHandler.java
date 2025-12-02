package com.example.finapp.exception;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ApiException.class)
  public ResponseEntity<ErrorResponse> handleApi(ApiException ex) {
    return ResponseEntity.status(ex.getStatus())
      .contentType(MediaType.APPLICATION_JSON)
      .body(new ErrorResponse(ex.getCode(), ex.getMessage(), Instant.now()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
    String msg = ex.getBindingResult().getFieldErrors().stream()
      .map(fe -> fe.getField() + " " + fe.getDefaultMessage())
      .collect(Collectors.joining("; "));
    return ResponseEntity.badRequest()
      .contentType(MediaType.APPLICATION_JSON)
      .body(new ErrorResponse("VALIDATION_ERROR", msg, Instant.now()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleOther(Exception ex) {
    return ResponseEntity.internalServerError()
      .contentType(MediaType.APPLICATION_JSON)
      .body(new ErrorResponse("INTERNAL_ERROR", ex.getMessage(), Instant.now()));
  }
}
