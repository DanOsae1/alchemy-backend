package com.osaebros.alchemyBackend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class AlcheyControllerAdvice {

    @ExceptionHandler(OrderNotFoundException.class)
    public ErrorResponse handleOrderNotFoundException(OrderNotFoundException ex) {
        return ErrorResponse.create(
                ex,
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }
}
