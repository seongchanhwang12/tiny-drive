package dev.chan.drive.app.item.service;

import dev.chan.drive.app.item.domain.DriveItem;
import dev.chan.drive.app.item.domain.ItemName;
import dev.chan.drive.app.item.domain.ItemStatus;
import dev.chan.drive.app.item.repository.ItemRepository;
import dev.chan.drive.error.ApiException;
import dev.chan.drive.error.CommonErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class RestoreItemServiceTest {

    @InjectMocks
    private RestoreItemService sut;

    @Mock
    ItemRepository itemRepository;


    @Test
    void 파일이_없으면_예외를_던진다() {
        // given
        given(itemRepository.findById(1L)).willReturn(Optional.empty());

        // when && then
        assertThatThrownBy(() -> sut.restore(99L, 1L))
                .isInstanceOfSatisfying(ApiException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(CommonErrorCode.NOT_FOUND));

    }

    @Test
    void 휴지통에_선택한_파일이_존재하면_복원한다() {
        // given
        long userId = 99L;
        long itemId = 1L;
        ItemName itemName = ItemName.of("test.txt");

        DriveItem file = DriveItem.builder()
                .driveId(99L)
                .size(10L)
                .name(itemName)
                .mimeType("text/plain")
                .status(ItemStatus.TRASHED)
                .parentId(0L)
                .ownerId(userId)
                .build();

        ReflectionTestUtils.setField(file, "id", itemId);

        given(itemRepository.findById(itemId)).willReturn(Optional.of(file));


        // when
        RestoreItemService.Output output = sut.restore(userId, itemId);

        // then
        assertThat(output.itemStatus()).isEqualTo(ItemStatus.ACTIVE);
        assertThat(output.itemName()).isEqualTo(itemName);


    }

}