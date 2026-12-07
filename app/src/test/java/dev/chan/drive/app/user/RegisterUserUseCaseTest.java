package dev.chan.drive.app.user;

import dev.chan.drive.app.user.controller.*;
import dev.chan.drive.app.user.service.*;
import dev.chan.drive.app.user.domain.*;
import dev.chan.drive.app.user.repository.*;


import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import dev.chan.drive.app.drive.domain.Drive;
import dev.chan.drive.app.drive.domain.DriveType;
import dev.chan.drive.app.item.domain.DriveItem;
import dev.chan.drive.app.item.repository.ItemRepository;
import dev.chan.drive.error.ApiException;
import dev.chan.drive.error.CustomErrorCode;
import dev.chan.drive.app.drive.repository.DriveRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("회원가입 유스케이스")
@ExtendWith(MockitoExtension.class)
class RegisterUserUseCaseTest {

  private static final Long USER_ID = 1L;
  private static final Long DRIVE_ID = 10L;
  private static final String VALID_EMAIL = "test@example.com";
  private static final String VALID_PASSWORD = "Password123!";
  private static final String ENCODED_PASSWORD = "Encoded-password";

  @InjectMocks RegisterUserUseCase registerUserUseCase;

  @Mock UserRepository userRepository;

  @Mock DriveRepository driveRepository;

  @Mock PasswordEncoder passwordEncoder;

  @Mock PasswordPolicy passwordPolicy;

  @Mock ItemRepository itemRepository;

  @DisplayName("전달받은 값이 유효하면 회원가입에 성공하고 개인문서함을 생성하고, 루트 폴더가 생성된다")
  @Test
  void register_user_success() {
    // given
    final RegisterUserUseCase.Input input = validInput();

    given(passwordEncoder.encode(any())).willReturn(ENCODED_PASSWORD);
    given(userRepository.existsByEmail(input.email())).willReturn(false);
    given(userRepository.save(any(User.class))).willReturn(savedUser());

    final Drive personal = savedPersonalDrive();
    given(driveRepository.save(any(Drive.class))).willReturn(personal);

    // when
    final RegisterUserUseCase.Output output = registerUserUseCase.execute(input);

    // then
    assertThat(output.userId()).isEqualTo(USER_ID);
    assertThat(output.email()).isEqualTo(VALID_EMAIL);
    assertThat(output.driveId()).isEqualTo(DRIVE_ID);

    then(userRepository).should().existsByEmail(VALID_EMAIL);
    then(passwordPolicy).should().validate(VALID_PASSWORD);
    then(passwordEncoder).should().encode(VALID_PASSWORD);
    then(userRepository).should().save(any(User.class));
    then(driveRepository).should().save(any(Drive.class));

    final ArgumentCaptor<DriveItem> itemCaptor = ArgumentCaptor.forClass(DriveItem.class);

    then(itemRepository).should().save(itemCaptor.capture());
    final DriveItem item = itemCaptor.getValue();
    assertThat(item.getDriveId()).isEqualTo(DRIVE_ID);
    assertThat(item.getOwnerId()).isEqualTo(USER_ID);
  }

  @DisplayName("이미 존재하는 이메일이면 회원가입에 실패하고 개인문서함을 생성하지 않는다")
  @Test
  void fail_when_email_already_exists() {
    // given
    final RegisterUserUseCase.Input input = validInput();

    given(userRepository.existsByEmail(input.email())).willReturn(true);

    // when & then
    final ApiException result =
        assertThrows(ApiException.class, () -> registerUserUseCase.execute(input));

    assertThat(result.getErrorCode()).isEqualTo(CustomErrorCode.DUPLICATE_EMAIL);

    then(userRepository).should().existsByEmail(VALID_EMAIL);
    then(passwordEncoder).should(never()).encode(VALID_PASSWORD);
    then(userRepository).should(never()).save(any(User.class));
    then(driveRepository).should(never()).save(any(Drive.class));
  }

  private RegisterUserUseCase.Input validInput() {
    return new RegisterUserUseCase.Input(VALID_EMAIL, VALID_PASSWORD);
  }

  private User savedUser() {
    final User user = User.register(VALID_EMAIL, VALID_PASSWORD);
    ReflectionTestUtils.setField(user, "id", 1L);
    return user;
  }

  private Drive savedPersonalDrive() {
    final Drive drive = Drive.builder().ownerId(USER_ID).type(DriveType.PERSONAL).build();
    ReflectionTestUtils.setField(drive, "id", 10L);
    return drive;
  }
}
