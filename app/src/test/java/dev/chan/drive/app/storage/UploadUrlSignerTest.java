package dev.chan.drive.app.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@ExtendWith(MockitoExtension.class)
class UploadUrlSignerTest {

  @InjectMocks UploadUrlSigner sut;
  @Mock S3Presigner s3Presigner;
  @Mock PresignedPutObjectRequest signedRequest;
  @Mock AwsProperties properties;

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {" "})
  void 파일키와_컨텐트_타입이_비어있으면_presigned_URL을_발급하지_않는다(final String objectKey) {
    assertThatThrownBy(() -> sut.createPutUrl(objectKey, "text/plain"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {" "})
  void 컨텐트_타입이_비어있으면_presigned_url을_발급하지_않는다(final String contentType) {
    assertThatThrownBy(() -> sut.createPutUrl("f-123", contentType))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void 유효한_컨텐트_타입과_filekey가_주어지면_url을_발급한다() throws MalformedURLException {
    // given
    final URL expectedUri =
        URI.create("https://example-bucket.s3.amazonaws.com/test-key?signature=dummy").toURL();
    final Instant expectedExpiration = Instant.parse("2026-12-01T00:10:00Z");

    given(properties.bucket()).willReturn("tiny-drive-uploads-dev-abc123");

    given(s3Presigner.presignPutObject(any(PutObjectPresignRequest.class)))
        .willReturn(signedRequest);

    given(signedRequest.url()).willReturn(expectedUri);
    given(signedRequest.expiration()).willReturn(expectedExpiration);

    // when
    final PresignedUpload result = sut.createPutUrl("file-1234-5678", "text/plain");

    // then
    assertThat(result.url()).isEqualTo(expectedUri);
    assertThat(result.expiresAt()).isEqualTo(expectedExpiration);
    assertThat(result.requiredHeaders().get("Content-Type")).isEqualTo("text/plain");
  }
}
