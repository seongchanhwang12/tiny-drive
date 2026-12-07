package dev.chan.drive.app.auth.service;

import dev.chan.drive.app.auth.domain.AccessToken;
import dev.chan.drive.app.auth.domain.Principal;

import dev.chan.drive.app.user.domain.User;
import dev.chan.drive.app.user.repository.UserRepository;
import dev.chan.drive.config.JwtTokenProvider;
import dev.chan.drive.error.CustomErrorCode;
import dev.chan.drive.error.ApiException;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoginUseCase {
  private final PasswordEncoder passwordEncoder;
  private final UserRepository userRepository;
  private final JwtTokenProvider tokenProvider;

  public record Input(@NotEmpty @Email String email, @NotBlank String pw) {}

  @Transactional(readOnly = true)
  public AccessToken execute(final Input input) {
    final String rawPw = input.pw;

    final User user =
        userRepository
            .findByEmail(input.email)
            .filter(u -> passwordEncoder.matches(rawPw, u.getPw()))
            .orElseThrow(() -> new ApiException(CustomErrorCode.INVALID_CREDENTIALS));

    final Principal principal = Principal.from(user);
    return tokenProvider.issue(principal);
  }
}
