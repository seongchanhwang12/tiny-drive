package dev.chan.drive.app.item;

import dev.chan.drive.app.item.domain.CustomMimeTypes;
import dev.chan.drive.app.item.domain.DriveItem;
import dev.chan.drive.app.item.domain.ItemName;
import dev.chan.drive.app.item.domain.ItemStatus;
import org.springframework.test.util.ReflectionTestUtils;

public class DriveItemFixture {

    private static final long ANY_DRIVE_ID = 1L;
    public static final String ANY_FOLDER_NAME = "새폴더";

    public static DriveItem rootFolder(final long driveId, final long userId) {
        return DriveItem.createRoot(driveId, userId);
    }

    public static DriveItem file(final long parentId, final String name, final long userId) {
        final DriveItem file =
                DriveItem.builder()
                        .driveId(ANY_DRIVE_ID)
                        .name(ItemName.of(name))
                        .size(10L)
                        .mimeType("text/plain")
                        .parentId(parentId)
                        .ownerId(userId)
                        .build();

        ReflectionTestUtils.setField(file, "id", 1L);

        return file;
    }

    public static DriveItem folderWithId(final Long id, final Long parentId, final long userId) {
        final DriveItem item = folder(parentId, ANY_FOLDER_NAME, userId);
        ReflectionTestUtils.setField(item, "id", id);
        return item;
    }

    public static DriveItem folder(final Long parentId, final String name, final long userId) {
        return DriveItem.builder()
                .driveId(ANY_DRIVE_ID)
                .name(ItemName.of(name))
                .size(0L)
                .status(ItemStatus.ACTIVE)
                .mimeType(CustomMimeTypes.FOLDER)
                .parentId(parentId)
                .ownerId(userId)
                .build();
    }
}
