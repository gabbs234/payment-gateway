package com.ficmart.gateway;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(Exceptions.BankRejectedException.class)
    public ResponseEntity<Map<String, String>> rejected(
            Exceptions.BankRejectedException e) {
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_CONTENT)
                .body(Map.of(
                        "error", "PAYMENT_DECLINED",
                        "detail", e.getMessage()));
    }

    @ExceptionHandler(Exceptions.BankUnavailableException.class)
    public ResponseEntity<Map<String, String>> unavailable(
            Exceptions.BankUnavailableException e) {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "error", "BANK_UNAVAILABLE",
                        "detail", "Payment is being processed. "
                                + "Check status by order id shortly."));

    }

        @ExceptionHandler(IllegalArgumentException.class)
public ResponseEntity<Map<String, String>> notFound(
        IllegalArgumentException e) {
    return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(Map.of(
                    "error", "NOT_FOUND",
                    "detail", e.getMessage()));
}

@ExceptionHandler(IllegalStateException.class)
public ResponseEntity<Map<String, String>> badState(
        IllegalStateException e) {
    return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(Map.of(
                    "error", "INVALID_STATE",
                    "detail", e.getMessage()));
        }
}