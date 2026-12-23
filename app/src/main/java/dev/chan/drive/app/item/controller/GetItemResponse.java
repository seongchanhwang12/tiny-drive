package dev.chan.drive.app.item.controller;

import dev.chan.drive.app.item.domain.DriveItem;
import dev.chan.drive.app.item.domain.ItemStatus;

import java.time.LocalDateTime;

public record GetItemResponse(
        long itemId,
        String name,
        String mimeType,
        long size,
        Long parentId,
        boolean trashed,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        OwnerResponse owner) {

    public static GetItemResponse from(final DriveItem item) {
        return new GetItemResponse(
                item.getId(),
                item.getName().getValue(),
                item.getMimeType(),
                item.getSize(),
                item.getParentId(),
                item.getStatus() != ItemStatus.ACTIVE,
                item.getCreatedAt(),
                item.getLastModifiedAt(),
                new OwnerResponse(item.getOwnerId(), null));
    }

    public record OwnerResponse(long userId, String name) {
    }
}
