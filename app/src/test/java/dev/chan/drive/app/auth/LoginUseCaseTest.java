package dev.chan.drive.app.auth;

import dev.chan.drive.app.auth.controller.*;
import dev.chan.drive.app.auth.service.*;
import dev.chan.drive.app.auth.domain.*;


import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import dev.chan.drive.app.user.domain.User;
import dev.chan.drive.app.user.repository.UserRepository;
import dev.chan.drive.config.JwtTokenProvider;
import dev.chan.drive.error.CustomErrorCode;
import dev.chan.drive.error.ApiException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseTest {

  private static final String EMAIL = "email@email.com";
  private static final String RAW_PASSWORD = "email@email.com";
  private static final String ENCODED_PASSWORD = "encoded-password";

  @InjectMocks LoginUseCase sut;
  @Mock PasswordEncoder passwordEncoder;
  @Mock UserRepository userRepository;
  @Mock JwtTokenProvider tokenProvider;

  @Test
  void 비밀번호가_일치하지_않으면_로그인을_거부한다() {
    // Given
    final User user = User.register(EMAIL, ENCODED_PASSWORD);

    given(userRepository.findByEmail(EMAIL)).willReturn(Optional.of(user));
    given(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD)).willReturn(false);

    // When / Then
    assertThatThrownBy(() -> sut.execute(new LoginUseCase.Input(EMAIL, RAW_PASSWORD)))
        .isInstanceOfSatisfying(
            ApiException.class,
            exception -> assertThat(exception.getErrorCode()).isEqualTo(CustomErrorCode.INVALID_CREDENTIALS));
  }

  @Test
  void 등록되지_않은_사용자가_로그인을_요청하면_인증을_거부한다() {
    // Given
    given(userRepository.findByEmail(EMAIL)).willReturn(Optional.empty());

    // When / Then
    assertThatThrownBy(() -> sut.execute(new LoginUseCase.Input(EMAIL, RAW_PASSWORD)))
        .isInstanceOfSatisfying(
            ApiException.class,
            exception -> assertThat(exception.getErrorCode()).isEqualTo(CustomErrorCode.INVALID_CREDENTIALS));
  }

  @Test
  void 올바른_인증정보가_주어지면_접근_토큰을_발급한다() {
    // Given
    final User user = User.register(EMAIL, ENCODED_PASSWORD);
    ReflectionTestUtils.setField(user, "id", 1L);

    final Principal principal = Principal.from(user);
    final AccessToken accessToken = new AccessToken("token", "bearer", 1800L);

    given(userRepository.findByEmail(anyString())).willReturn(Optional.of(user));
    given(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD)).willReturn(true);
    given(tokenProvider.issue(principal)).willReturn(accessToken);

    // When
    final AccessToken result = sut.execute(new LoginUseCase.Input(EMAIL, RAW_PASSWORD));

    // Then
    assertThat(result.value()).isEqualTo("token");
    then(userRepository).should().findByEmail(EMAIL);

    then(passwordEncoder).should().matches(RAW_PASSWORD, ENCODED_PASSWORD);
    then(tokenProvider).should().issue(principal);
  }
}
