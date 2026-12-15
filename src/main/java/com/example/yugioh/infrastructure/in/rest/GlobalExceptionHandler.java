package com.example.yugioh.infrastructure.in.rest;

import com.example.yugioh.domain.card.exception.CardNotFoundException;
import com.example.yugioh.domain.deck.exception.DeckNameAlreadyUsedException;
import com.example.yugioh.domain.deck.exception.DeckNotFoundException;
import com.example.yugioh.domain.deck.exception.CardNotFoundInDeckException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DeckNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleDeckNotFound(
            DeckNotFoundException exception
    ) {
        return error(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler({CardNotFoundException.class, CardNotFoundInDeckException.class})
    public ResponseEntity<Map<String, String>> handleCardNotFound(
            RuntimeException exception
    ) {
        return error(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(DeckNameAlreadyUsedException.class)
    public ResponseEntity<Map<String, String>> handleDeckNameAlreadyUsed(
            DeckNameAlreadyUsedException exception
    ) {
        return error(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(
            IllegalArgumentException exception
    ) {
        return error(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(
            MethodArgumentNotValidException exception
    ) {
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(fieldError -> fieldError.getDefaultMessage())
                .orElse("Invalid request");

        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadableBody(
            HttpMessageNotReadableException exception
    ) {
        return error(HttpStatus.BAD_REQUEST, "Malformed request body");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> handleMaxUploadSize(
            MaxUploadSizeExceededException exception
    ) {
        return error(HttpStatus.PAYLOAD_TOO_LARGE, "Image must be 5 MB or smaller");
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<Map<String, String>> handleMissingPart(
            MissingServletRequestPartException exception
    ) {
        return error(HttpStatus.BAD_REQUEST, "Image file is required");
    }

    private ResponseEntity<Map<String, String>> error(
            HttpStatus status,
            String message
    ) {
        log.warn("{} - {}", status.value(), message);

        return ResponseEntity
                .status(status)
                .body(Map.of("message", message != null ? message : status.getReasonPhrase()));
    }
}
