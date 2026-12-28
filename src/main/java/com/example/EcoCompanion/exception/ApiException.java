package com.example.EcoCompanion.exception;

import org.springframework.http.HttpStatus;

/** Errore applicativo con stato HTTP e codice stabile (vedi {@link ErrorCode}). */
public class ApiException extends RuntimeException {

  private final HttpStatus status;
  private final ErrorCode code;

  public ApiException(HttpStatus status, ErrorCode code, String message) {
    super(message);
    this.status = status;
    this.code = code;
  }

  public static ApiException validazione(String message) {
    return new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.VALIDAZIONE, message);
  }

  public static ApiException nonTrovato(String message) {
    return new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NON_TROVATO, message);
  }

  public static ApiException conflitto(ErrorCode code, String message) {
    return new ApiException(HttpStatus.CONFLICT, code, message);
  }

  public HttpStatus getStatus() {
    return status;
  }

  public ErrorCode getCode() {
    return code;
  }
}
