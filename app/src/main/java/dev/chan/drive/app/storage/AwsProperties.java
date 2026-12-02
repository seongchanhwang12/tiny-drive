package dev.chan.drive.app.storage;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "storage.aws")
public record AwsProperties(String bucket, String region, Duration presignedUrlTtl) {
  /**
   * aws presingurl 최대 유효기간은 7일이다. 최대 유효 기간을 넘지 않도록 검증.
   *
   * @param bucket
   * @param region
   * @param presignedUrlTtl
   */
  public AwsProperties {
    if (presignedUrlTtl == null
        || presignedUrlTtl.isZero()
        || presignedUrlTtl.isNegative()
        || presignedUrlTtl.compareTo(Duration.ofDays(7)) > 0) {
      throw new IllegalArgumentException(
          "presignedUrlTtl must be greater than 0 and no longer than 7 days");
    }
  }
}
