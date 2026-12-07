package dev.chan.drive.app.user;

import dev.chan.drive.app.user.controller.*;
import dev.chan.drive.app.user.service.*;
import dev.chan.drive.app.user.domain.*;
import dev.chan.drive.app.user.repository.*;


import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import dev.chan.drive.config.MysqlJpaTest;

@MysqlJpaTest
class UserRepositoryTest {
  @Autowired UserRepository userRepository;

  @Test
  void 이메일을_가진_회원이_저장되면_해당_이메일의_존재를_확인한다() {
    // Given
    final User user = User.builder().email("valid@email.com").pw("Password12!").build();

    // When
    final User save = userRepository.save(user);
    final boolean result = userRepository.existsByEmail("valid@email.com");

    // Then
    assertThat(result).isTrue();
    assertThat(save.getId()).isNotNull();
    assertThat(save.getEmail()).isEqualTo("valid@email.com");
    assertThat(save.getPw()).isEqualTo("Password12!");
  }
}
