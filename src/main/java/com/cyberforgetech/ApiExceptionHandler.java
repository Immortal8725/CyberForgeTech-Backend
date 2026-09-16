package com.cyberforgetech;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class ApiExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ProblemDetail validation(MethodArgumentNotValidException ex) {
    var detail = ProblemDetail.forStatusAndDetail(
        HttpStatus.BAD_REQUEST,
        ex.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(error -> error.getDefaultMessage())
            .orElse("Invalid request."));
    detail.setProperty("error", detail.getDetail());
    return detail;
  }

  @ExceptionHandler(ApiException.class)
  ProblemDetail api(ApiException ex) {
    var detail = ProblemDetail.forStatusAndDetail(ex.status(), ex.getMessage());
    detail.setProperty("error", ex.getMessage());
    return detail;
  }
}
