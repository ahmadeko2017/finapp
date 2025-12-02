package com.example.finapp.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ApiException extends RuntimeException {
  private final String code;
  private final HttpStatus status;

  public ApiException(String code, String message, HttpStatus status) {
    super(message);
    this.code = code;
    this.status = status;
  }

  public static ApiException badRequest(String code, String message) {
    return new ApiException(code, message, HttpStatus.BAD_REQUEST);
  }

  public static ApiException unauthorized(String code, String message) {
    return new ApiException(code, message, HttpStatus.UNAUTHORIZED);
  }

  public static ApiException forbidden(String code, String message) {
    return new ApiException(code, message, HttpStatus.FORBIDDEN);
  }

  public static ApiException notFound(String code, String message) {
    return new ApiException(code, message, HttpStatus.NOT_FOUND);
  }

  public static ApiException tooManyRequests(String code, String message) {
    return new ApiException(code, message, HttpStatus.TOO_MANY_REQUESTS);
  }
}
