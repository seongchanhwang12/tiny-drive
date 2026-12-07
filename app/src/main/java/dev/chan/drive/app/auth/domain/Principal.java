package dev.chan.drive.app.auth.domain;

import dev.chan.drive.app.user.domain.User;

public record Principal(Long userId) {
  public static Principal from(final User user) {
    return new Principal(user.getId());
  }

  public String getSubject() {
    return userId.toString();
  }
}
