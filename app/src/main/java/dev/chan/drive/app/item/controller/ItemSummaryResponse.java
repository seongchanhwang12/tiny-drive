package dev.chan.drive.app.item.controller;

import dev.chan.drive.app.item.domain.DriveItem;
import java.time.LocalDateTime;

public record ItemSummaryResponse(
    long itemId,
    String name,
    String mimeType,
    long size,
    boolean trashed,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {

  public static ItemSummaryResponse from(final DriveItem item) {
    return new ItemSummaryResponse(
        item.getId(),
        item.getName().getValue(),
        item.getMimeType(),
        item.getSize(),
        item.isTrashed(),
        item.getCreatedAt(),
        item.getLastModifiedAt());
  }
}
