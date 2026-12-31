package dev.chan.drive.app.item.service;

import dev.chan.drive.app.item.repository.ItemRepository;
import dev.chan.drive.error.ApiException;
import dev.chan.drive.error.CommonErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class TrashItemServiceTest {

    @InjectMocks
    TrashItemService sut;

    @Mock
    ItemRepository itemRepository;

    @Test
    void 휴지통_유스케이스는_트랜잭션으로_실행된다() throws NoSuchMethodException {
        // when
        final boolean transactional = TrashItemService.class
                .getMethod("trashAll", long.class, List.class)
                .isAnnotationPresent(Transactional.class);

        // then
        assertThat(transactional).isTrue();
    }

    @Test
    void 주어진_아이템을_모두_휴지통상태로_변경한다() {
        // given
        List<Long> deleteItemIds = List.of(1L, 2L, 3L);
        long userId = 99L;

        // when
        sut.trashAll(userId, deleteItemIds);

        // then
        then(itemRepository).should().bulkTrash(deleteItemIds, userId);
    }

    @Test
    void 주어진_대상_목록이_없으면_종료한다() {
        // given
        List<Long> emptyIds = List.of();
        long userId = 99L;

        // when & then
        assertThatCode(() -> sut.trashAll(userId, emptyIds)).doesNotThrowAnyException();
        then(itemRepository).should(never()).bulkTrash(anyList(), anyLong());
    }

    @Test
    void 파일이_없으면_예외를_던진다() {
        // given
        given(itemRepository.findById(1L)).willReturn(Optional.empty());

        // when && then
        assertThatThrownBy(() -> sut.trash(99L, 1L))
                .isInstanceOfSatisfying(ApiException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(CommonErrorCode.NOT_FOUND));

    }

}
