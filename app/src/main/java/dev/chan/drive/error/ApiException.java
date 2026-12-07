package dev.chan.drive.error;

import lombok.Getter;

@Getter
public class ApiException extends RuntimeException {
  private final ErrorCode errorCode;

  public ApiException(final ErrorCode errorCode, final String message) {
    super(message);
    this.errorCode = errorCode;
  }

  public ApiException(final ErrorCode errorCode) {
    super(errorCode.message());
    this.errorCode = errorCode;
  }
}
