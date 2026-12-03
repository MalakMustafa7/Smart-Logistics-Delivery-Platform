package com.example.smartlogistics.exception;

import com.example.smartlogistics.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.stream.Collectors;


@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler({
            InvalidQuoteTokenException.class,
            ExpiredKeyException.class
    })
    public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException ex) {

        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }


//    @ExceptionHandler({
//            InvalidRefreshTokenException.class,
//            RefreshTokenReuseException.class,
//            AuthenticationException.class
//    })
//    public ResponseEntity<ErrorResponse> handleUnauthorized(RuntimeException ex) {
//
//        return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage());
//    }


    @ExceptionHandler({
            AccessDeniedException.class,
            QuoteOwnershipException.class
    })
    public ResponseEntity<ErrorResponse> handleForbidden(RuntimeException ex) {

        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage());
    }


    @ExceptionHandler({
            ResourceNotFoundException.class,
            UserNotFoundException.class
    })
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException ex) {

        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler({
            EmailAlreadyExistsException.class,
            InvalidAgentApprovalStateException.class,
            InvalidOperationException.class,
            InvalidShipmentTransitionException.class,
            QuoteAlreadyUsedException.class
    })
    public ResponseEntity<ErrorResponse> handleConflict(RuntimeException ex) {

        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }



    @ExceptionHandler(InvalidORSResponseException.class)
    public ResponseEntity<ErrorResponse> handleORSResponse(InvalidORSResponseException ex) {

        return buildResponse(
                HttpStatus.BAD_GATEWAY,
                ex.getMessage()
        );
    }


    @ExceptionHandler(NoAvailableAgentException.class)
    public ResponseEntity<ErrorResponse> handleNoAvailableAgent(
            NoAvailableAgentException ex) {

        return buildResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                ex.getMessage()
        );
    }



    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining("; "));

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                message
        );
    }



    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message) {

        ErrorResponse errorResponse = new ErrorResponse(
                String.valueOf(status.value()),
                message,
                LocalDateTime.now()
        );

        return ResponseEntity.status(status).body(errorResponse);
    }

}

