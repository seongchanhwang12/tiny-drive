package dev.chan.drive.app.item;

import dev.chan.drive.app.item.controller.*;
import dev.chan.drive.app.item.service.*;
import dev.chan.drive.app.item.domain.*;
import dev.chan.drive.app.item.repository.*;


import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.chan.drive.error.ApiException;
import dev.chan.drive.error.CommonErrorCode;
import org.apiguardian.api.API;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.util.UUID;

class DriveItemTest {

    private static final Long OWNER_ID = 1L;
    private static final Long FILE_SIZE = 100L;
    private static final ItemName FILE_NAME = ItemName.of("memo.txt");
    private static final String FILE_MIME_TYPE = "application/octet-stream";
    private static final ItemName FOLDER_NAME = ItemName.of("newfolder");
    private static final String FOLDER_MIME_TYPE = CustomMimeTypes.FOLDER;
    private static final Long DRIVE_ID = 10L;

    @Test
    void 파일이_부모로_주어지면_하위_항목_생성을_거부한다() {
        // Given
        final DriveItem parent =
                DriveItem.builder()
                        .driveId(DRIVE_ID)
                        .mimeType("application/octet-stream")
                        .name(ItemName.of("새문서"))
                        .ownerId(OWNER_ID)
                        .size(FILE_SIZE)
                        .build();

        final long folderSize = 0L;

        // When / Then
        assertThatThrownBy(
                () -> DriveItem.createUnder(parent, FILE_NAME, null, FOLDER_MIME_TYPE, folderSize, OWNER_ID))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void 폴더_MIME_타입이_주어지면_폴더를_생성한다() {
        // Given
        final DriveItem parent = DriveItemFixture.rootFolder(1L, 1L);
        final long size = 0L;

        // When
        final DriveItem newItem =
                DriveItem.createUnder(parent, FOLDER_NAME, null, FOLDER_MIME_TYPE, size, OWNER_ID);

        // Then
        assertThat(newItem.isFolder()).isTrue();
        assertThat(newItem.getFileKey()).isNull();
    }

    @Test
    void 파일_생성시_주입된_UUID를_fileKey로_사용한다() {
        // Given
        final DriveItem parent = DriveItemFixture.rootFolder(1L, OWNER_ID);
        final String fileKey = UUID.randomUUID().toString();

        // When
        final DriveItem newItem =
                DriveItem.createUnder(parent, FILE_NAME, fileKey, FILE_MIME_TYPE, FILE_SIZE, OWNER_ID);

        // Then
        assertThat(newItem.getFileKey()).isEqualTo(fileKey);
    }

    @Test
    void 크기가_0이_아닌_폴더가_주어지면_생성을_거부한다() {
        // Given
        final DriveItem parent = DriveItemFixture.rootFolder(1L, 1L);
        final long size = 1024L;

        // When / Then
        assertThatThrownBy(
                () -> DriveItem.createUnder(parent, FOLDER_NAME, null, FOLDER_MIME_TYPE, size, OWNER_ID))
                .isInstanceOfSatisfying(
                        ApiException.class,
                        exception ->
                                assertThat(exception.getErrorCode()).isEqualTo(CommonErrorCode.INVALID_STATE));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void 파일_크기가_양수가_아니면_생성을_거부한다(final long fileSize) {
        // Given
        final DriveItem parent = DriveItemFixture.rootFolder(1L, OWNER_ID);

        // When / Then
        assertThatThrownBy(
                () -> DriveItem.createUnder(parent, FILE_NAME, UUID.randomUUID().toString(), FILE_MIME_TYPE, fileSize, OWNER_ID))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void 지원하지_않는_MIME_타입이_주어지면_항목_생성을_거부한다() {
        // Given
        final DriveItem parent = DriveItemFixture.rootFolder(1L, 1L);
        final String unsupportedType = "application/unsupported";

        // When / Then
        assertThatThrownBy(
                () -> DriveItem.createUnder(parent, FILE_NAME, UUID.randomUUID().toString(), unsupportedType, FILE_SIZE, OWNER_ID))
                .isInstanceOfSatisfying(
                        ApiException.class,
                        exception ->
                                assertThat(exception.getErrorCode()).isEqualTo(CommonErrorCode.INVALID_PARAM));
    }

    @Test
    void 루트는_휴지통으로_이동_할_수_없다() {
        // given
        DriveItem ROOT = DriveItem.builder()
                .driveId(99L)
                .parentId(null)
                .name(ItemName.of("개인 문서함"))
                .mimeType(CustomMimeTypes.FOLDER)
                .ownerId(10L)
                .build();

        // when && then
        assertThatThrownBy(ROOT::moveToTrash)
                .isInstanceOfSatisfying(ApiException.class, ex ->
                        assertThat(ex.getErrorCode())
                                .isEqualTo(CommonErrorCode.FORBIDDEN));

    }

    @Test
    void 삭제중인_파일은_휴지통_이동할_수_없다() {
        // given
        DriveItem file = DriveItem.builder()
                .driveId(99L)
                .parentId(0L)
                .size(100L)
                .name(ItemName.of("삭제중인 문서.txt"))
                .mimeType("text/plain")
                .status(ItemStatus.PURGING)
                .ownerId(10L)
                .build();

        // when && then
        assertThatThrownBy(file::moveToTrash)
                .isInstanceOfSatisfying(ApiException.class, ex ->
                        assertThat(ex.getErrorCode())
                                .isEqualTo(CommonErrorCode.INVALID_STATE));

    }

    @Test
    void 활성_파일을_휴지통_이동_할_수_있다() {
        // given
        DriveItem file = DriveItem.builder()
                .driveId(99L)
                .parentId(0L)
                .size(100L)
                .name(ItemName.of("file.txt"))
                .mimeType("text/plain")
                .status(ItemStatus.ACTIVE)
                .ownerId(10L)
                .build();

        // when
        file.moveToTrash();

        // then
        assertThat(file.getStatus()).isEqualTo(ItemStatus.TRASHED);
    }

    @Test
    void 휴지통에_있는_파일을_복원할_수_있다() {
        // given
        DriveItem file = DriveItem.builder()
                .driveId(99L)
                .parentId(0L)
                .size(100L)
                .name(ItemName.of("file.txt"))
                .mimeType("text/plain")
                .status(ItemStatus.TRASHED)
                .ownerId(10L)
                .build();

        // when
        file.restore();

        // then
        assertThat(file.getStatus()).isEqualTo(ItemStatus.ACTIVE);
    }

    @Test
    void 삭제중인_파일은_복원할_수_없다() {
        // given
        DriveItem file = DriveItem.builder()
                .driveId(99L)
                .parentId(0L)
                .size(100L)
                .name(ItemName.of("file.txt"))
                .mimeType("text/plain")
                .status(ItemStatus.PURGING)
                .ownerId(10L)
                .build();


        // when && then
        assertThatThrownBy(file::moveToTrash)
                .isInstanceOfSatisfying(ApiException.class, ex ->
                        assertThat(ex.getErrorCode())
                                .isEqualTo(CommonErrorCode.INVALID_STATE));

    }
}
