package dev.chan.drive.app.user.service;

import dev.chan.drive.error.ApiException;
import dev.chan.drive.error.CustomErrorCode;
import org.springframework.stereotype.Component;

@Component
public class PasswordPolicy {
  public void validate(String pw) {

    if (pw == null
        || pw.isBlank()
        || pw.length() < 10
        || !containsUppercase(pw)
        || !containsSpecialCharacter(pw)) {

      throw new ApiException(CustomErrorCode.INVALID_PASSWORD);
    }
  }

  private boolean containsSpecialCharacter(String pw) {
    return pw.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch));
  }

  private boolean containsUppercase(String pw) {
    return pw.chars().anyMatch(Character::isUpperCase);
  }
}
