package dev.chan.drive.app.storage;

import dev.chan.drive.app.common.Guard;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@Component
@RequiredArgsConstructor
public class UploadUrlSigner implements StoragePort {

  private final S3Presigner presigner;
  private final AwsProperties properties;

  @Override
  public PresignedUpload createPutUrl(final String objectKey, final String contentType) {
    Guard.notBlank(objectKey, "objectKey");
    Guard.notBlank(contentType, "contentType");

    final PutObjectRequest putObjectRequest =
        PutObjectRequest.builder()
            .bucket(properties.bucket())
            .key(objectKey)
            .contentType(contentType)
            .build();

    final PresignedPutObjectRequest signed =
        presigner.presignPutObject(
            PutObjectPresignRequest.builder()
                .signatureDuration(properties.presignedUrlTtl())
                .putObjectRequest(putObjectRequest)
                .build());

    return new PresignedUpload(
        signed.url(), Map.of("Content-Type", contentType), signed.expiration());
  }
}
