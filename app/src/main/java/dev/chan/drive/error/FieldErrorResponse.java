package dev.chan.drive.error;

import org.springframework.validation.FieldError;

public record FieldErrorResponse(String field, String message) {
  public static FieldErrorResponse from(final FieldError ex) {
    return new FieldErrorResponse(ex.getField(), ex.getDefaultMessage());
  }
}
