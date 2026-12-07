package dev.chan.drive.app.storage;

public interface StoragePort {

  PresignedUpload createPutUrl(final String objectKey, final String contentType);
}
