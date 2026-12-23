package dev.chan.drive.app.item.service;

import dev.chan.drive.app.item.domain.RestorePlacementDecision;
import dev.chan.drive.app.item.domain.RestorePlacementPolicy;
import dev.chan.drive.app.hierarchy.HierarchyService;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class RestoreServiceTest {

    private static final long VALID_USER_ID = 99L;

    @InjectMocks
    RestoreItemService sut;

    @Mock
    ItemRepository itemRepository;

    @Mock
    HierarchyService hierarchyService;

    @Mock
    RestorePlacementPolicy restorePlacementPolicy;

    @Test
    void 복원_유스케이스는_트랜잭션으로_실행된다() throws NoSuchMethodException {
        // when
        final boolean transactional = RestoreItemService.class
                .getMethod("restoreAll", long.class, List.class)
                .isAnnotationPresent(Transactional.class);

        // then
        assertThat(transactional).isTrue();
    }

    @Test
    void 기존_부모로_분류된_항목을_복원한다() {
        // given
        final var restoreItemIds = List.of(101L, 102L);
        final var result = new RestorePlacementDecision(
                List.of(101L, 102L), List.of(), List.of());
        given(hierarchyService.findAncestors(org.mockito.ArgumentMatchers.anySet())).willReturn(List.of());
        given(restorePlacementPolicy.decidePlacements(List.of())).willReturn(result);

        // when
        final RestorePlacementDecision actual = sut.restoreAll(VALID_USER_ID, restoreItemIds);

        // then
        assertThat(actual).isEqualTo(result);
        then(itemRepository).should().bulkRestore(result.underOriginalParent(), VALID_USER_ID);
        then(itemRepository).should(never()).findRootId(VALID_USER_ID);
        then(itemRepository).should(never()).bulkRestoreRoot(anyList(), anyLong(), anyLong());
    }

    @Test
    void 루트복원_기존부모복원_실패항목을_각각_처리한다() {
        // given
        final List<Long> restoreItemIds = List.of(100L, 101L, 102L);
        final var result = new RestorePlacementDecision(
                List.of(101L), List.of(100L), List.of(102L));
        given(hierarchyService.findAncestors(org.mockito.ArgumentMatchers.anySet())).willReturn(List.of());
        given(restorePlacementPolicy.decidePlacements(List.of())).willReturn(result);
        given(itemRepository.findRootId(VALID_USER_ID)).willReturn(1L);

        // when
        final RestorePlacementDecision actual = sut.restoreAll(VALID_USER_ID, restoreItemIds);

        // then
        assertThat(actual).isEqualTo(result);
        then(itemRepository).should().bulkRestoreRoot(result.underRoot(), 1L, VALID_USER_ID);
        then(itemRepository).should().bulkRestore(result.underOriginalParent(), VALID_USER_ID);
    }

    @Test
    void 복원목록이_비어있으면_INVALID_PARAM을_던지고_정책과_repository를_호출하지_않는다() {
        // when
        final ApiException exception = assertThrows(
                ApiException.class,
                () -> sut.restoreAll(VALID_USER_ID, List.of()));

        // then
        assertThat(exception.getErrorCode()).isEqualTo(CommonErrorCode.INVALID_PARAM);
        then(restorePlacementPolicy).shouldHaveNoInteractions();
        then(itemRepository).shouldHaveNoInteractions();
    }
}
