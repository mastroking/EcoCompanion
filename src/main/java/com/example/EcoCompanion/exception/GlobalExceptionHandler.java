package com.example.EcoCompanion.exception;

import java.time.Instant;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.validation.ConstraintViolationException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Gestione errori uniforme (voce 54): ogni errore ha timestamp, status, error, code (vedi {@link
 * ErrorCode}), message in italiano e correlationId per ritrovare la riga nei log.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  private final MessageSource messageSource;

  public GlobalExceptionHandler(MessageSource messageSource) {
    this.messageSource = messageSource;
  }

  @ExceptionHandler(ApiException.class)
  public ResponseEntity<Map<String, Object>> handleApi(ApiException ex) {
    return body(ex.getStatus(), ex.getCode(), ex.getMessage(), null);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
    Map<String, String> fields = new HashMap<>();
    ex.getBindingResult()
        .getFieldErrors()
        .forEach(error -> fields.put(error.getField(), error.getDefaultMessage()));
    ex.getBindingResult()
        .getGlobalErrors()
        .forEach(error -> fields.put(error.getObjectName(), error.getDefaultMessage()));
    return body(HttpStatus.BAD_REQUEST, ErrorCode.VALIDAZIONE, "Dati non validi", fields);
  }

  @ExceptionHandler(BadCredentialsException.class)
  public ResponseEntity<Map<String, Object>> handleBadCredentials(BadCredentialsException ex) {
    return body(
        HttpStatus.UNAUTHORIZED,
        ErrorCode.CREDENZIALI_NON_VALIDE,
        "Username o password non corretti",
        null);
  }

  @ExceptionHandler(LockedException.class)
  public ResponseEntity<Map<String, Object>> handleLocked(LockedException ex) {
    return body(
        HttpStatus.LOCKED,
        ErrorCode.ACCOUNT_BLOCCATO,
        "Account temporaneamente bloccato per troppi tentativi falliti",
        null);
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
    return body(HttpStatus.FORBIDDEN, ErrorCode.VIETATO, "Permessi insufficienti", null);
  }

  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<Map<String, Object>> handleNotFound(NoResourceFoundException ex) {
    return body(HttpStatus.NOT_FOUND, ErrorCode.NON_TROVATO, "Risorsa non trovata", null);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<Map<String, Object>> handleUnreadable(HttpMessageNotReadableException ex) {
    return body(
        HttpStatus.BAD_REQUEST, ErrorCode.VALIDAZIONE, "Corpo della richiesta non valido", null);
  }

  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public ResponseEntity<Map<String, Object>> handleUpload(MaxUploadSizeExceededException ex) {
    return body(
        HttpStatus.PAYLOAD_TOO_LARGE, ErrorCode.VALIDAZIONE, "File troppo grande (max 5 MB)", null);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<Map<String, Object>> handleConstraintViolation(
      ConstraintViolationException ex) {
    Map<String, String> fields = new HashMap<>();
    ex.getConstraintViolations()
        .forEach(v -> fields.put(v.getPropertyPath().toString(), v.getMessage()));
    return body(HttpStatus.BAD_REQUEST, ErrorCode.VALIDAZIONE, "Dati non validi", fields);
  }

  @ExceptionHandler({
    MethodArgumentTypeMismatchException.class,
    MissingServletRequestParameterException.class
  })
  public ResponseEntity<Map<String, Object>> handleParametroNonValido(Exception ex) {
    return body(
        HttpStatus.BAD_REQUEST, ErrorCode.VALIDAZIONE, "Parametro mancante o non valido", null);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
    return body(HttpStatus.BAD_REQUEST, ErrorCode.VALIDAZIONE, ex.getMessage(), null);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
    log.error("Errore interno non gestito", ex);
    String message =
        messageSource.getMessage("error.interno", null, "Errore interno del server", Locale.ITALIAN);
    return body(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.ERRORE_INTERNO, message, null);
  }

  private ResponseEntity<Map<String, Object>> body(
      HttpStatus status, ErrorCode code, String message, Object details) {
    Map<String, Object> payload = new HashMap<>();
    payload.put("timestamp", Instant.now().toString());
    payload.put("status", status.value());
    payload.put("error", status.getReasonPhrase());
    payload.put("code", code.name());
    payload.put("message", message);
    String correlationId = MDC.get("correlationId");
    if (correlationId != null) {
      payload.put("correlationId", correlationId);
    }
    if (details != null) {
      payload.put("details", details);
    }
    return ResponseEntity.status(status).body(payload);
  }
}
