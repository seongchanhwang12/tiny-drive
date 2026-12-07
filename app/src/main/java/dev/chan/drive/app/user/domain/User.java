package dev.chan.drive.app.user.domain;

import dev.chan.drive.app.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
@Table(
    name = "users",
    uniqueConstraints = {@UniqueConstraint(name = "uk_user_email", columnNames = "email")})
public class User extends BaseEntity {

  @Column(nullable = false, unique = true)
  private String email;

  @Column(nullable = false)
  private String pw;

  private User(final String email, final String pw) {
    this.email = email;
    this.pw = pw;
  }

  public static User register(final String email, final String pw) {
    return new User(email, pw);
  }
}
