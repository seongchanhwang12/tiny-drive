package dev.chan.drive.app.storage;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class AwsPropertiesTest {

  @ParameterizedTest
  @MethodSource("validTtls")
  void TTL은_0일보다_크고_7일_이하여야한다(Duration ttl) {
    assertThatCode(() -> new AwsProperties("test-bucket", "ap-northeast-2", ttl))
        .doesNotThrowAnyException();
  }

  static Stream<Duration> validTtls() {
    return Stream.of(Duration.ofMinutes(10), Duration.ofDays(7));
  }

  @ParameterizedTest
  @MethodSource("invalidTtls")
  void 유효하지_않은_TTL을_검증한다(Duration ttl) {
    assertThatThrownBy(() -> new AwsProperties("test-bucket", "ap-northeast-2", ttl))
        .isInstanceOf(IllegalArgumentException.class);
  }

  static Stream<Duration> invalidTtls() {
    return Stream.of(null, Duration.ZERO, Duration.ofSeconds(-1), Duration.ofDays(7).plusNanos(1));
  }
}
