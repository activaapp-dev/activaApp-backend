package com.activaapp.common.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException ex, HttpServletRequest request) {
        ResponseEntity.BodyBuilder response = ResponseEntity.status(ex.getStatus());
        if (ex instanceof TooManyRequestsException rateLimit && rateLimit.getRetryAfterSeconds() != null) {
            response.header(HttpHeaders.RETRY_AFTER, String.valueOf(rateLimit.getRetryAfterSeconds()));
        }
        return response.body(ErrorResponse.of(ex.getCode(), ex.getMessage(), ex.getDetails(), request.getRequestURI()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                          HttpServletRequest request) {
        List<ErrorResponse.ErrorDetail> details = new ArrayList<>();
        ex.getBindingResult().getFieldErrors().stream().map(this::toDetail).forEach(details::add);
        ex.getBindingResult().getGlobalErrors().stream()
                .map(error -> new ErrorResponse.ErrorDetail("confirmacion",
                        error.getDefaultMessage() == null ? "La solicitud no es válida." : error.getDefaultMessage()))
                .forEach(details::add);
        String message = details.isEmpty() ? "La solicitud no es válida." : details.get(0).message();
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(codigoValidacion(details), message, details, request.getRequestURI()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraint(ConstraintViolationException ex,
                                                          HttpServletRequest request) {
        List<ErrorResponse.ErrorDetail> details = ex.getConstraintViolations().stream()
                .map(v -> new ErrorResponse.ErrorDetail(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        String message = details.isEmpty() ? "La solicitud no es válida." : details.get(0).message();
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of("VALIDACION", message, details, request.getRequestURI()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex,
                                                          HttpServletRequest request) {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of("SOLICITUD_INVALIDA", "La solicitud no es válida.",
                        List.of(), request.getRequestURI()));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex,
                                                              HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.of("NO_AUTENTICADO", "Debes iniciar sesión.",
                        List.of(), request.getRequestURI()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex,
                                                            HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ErrorResponse.of("ACCESO_DENEGADO", "No tienes permisos para realizar esta acción.",
                        List.of(), request.getRequestURI()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Error no controlado en {}", request.getRequestURI(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("ERROR_INTERNO", "Ocurrió un error inesperado. Intenta nuevamente.",
                        List.of(), request.getRequestURI()));
    }

    private String codigoValidacion(List<ErrorResponse.ErrorDetail> details) {
        if (details.stream().anyMatch(detail -> "Este campo es obligatorio.".equals(detail.message()))) {
            return "CAMPO_OBLIGATORIO";
        }
        if (details.stream().anyMatch(detail -> "Las contraseñas no coinciden".equals(detail.message()))) {
            return "PASSWORD_NO_COINCIDE";
        }
        if (details.stream().anyMatch(detail -> "Complete todos los campos.".equals(detail.message()))) {
            return "VALIDACION";
        }
        if (details.stream().anyMatch(detail -> "email".equals(detail.field()))) {
            return "EMAIL_INVALIDO";
        }
        if (details.stream().anyMatch(detail -> "password".equals(detail.field()))) {
            return "PASSWORD_DEBIL";
        }
        return "VALIDACION";
    }

    private ErrorResponse.ErrorDetail toDetail(FieldError error) {
        String message = error.getDefaultMessage() == null ? "La solicitud no es válida." : error.getDefaultMessage();
        return new ErrorResponse.ErrorDetail(error.getField(), message);
    }
}
