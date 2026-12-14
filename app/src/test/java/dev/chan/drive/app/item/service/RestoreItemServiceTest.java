package dev.chan.drive.app.item.service;

import dev.chan.drive.app.hierarchy.HierarchyItem;
import dev.chan.drive.app.hierarchy.HierarchyRelation;
import dev.chan.drive.app.hierarchy.HierarchyService;
import dev.chan.drive.app.item.domain.ItemStatus;
import dev.chan.drive.app.item.repository.ItemRepository;
import dev.chan.drive.error.ApiException;
import dev.chan.drive.error.CommonErrorCode;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class RestoreItemServiceTest {

    private static final long VALID_USER_ID = 99L;

    @InjectMocks
    RestoreItemService sut;

    @Mock
    ItemRepository itemRepository;

    @Mock
    HierarchyService hierarchyService;

    @Test
    void 조상이_전부_활성화되어_있으면_기존_디렉토리에_복원한다() {
        // given
        final List<Long> restoreItemIds = List.of(10L, 20L, 30L);
        final List<HierarchyItem> activeAncestors = List.of(
                new HierarchyItem(0L, ItemStatus.ACTIVE, 1));
        final List<HierarchyRelation> ancestors = List.of(
                new HierarchyRelation(101L, activeAncestors),
                new HierarchyRelation(102L, activeAncestors),
                new HierarchyRelation(103L, activeAncestors));
        given(hierarchyService.findAncestors(anySet())).willReturn(ancestors);

        // when
        final RestoreItemService.Output output = sut.restoreAll(VALID_USER_ID, restoreItemIds);

        // then
        final ArgumentCaptor<List<Long>> restoreUnderOriginParentCaptor = ArgumentCaptor.forClass((List.class));
        then(itemRepository).should().bulkRestore(restoreUnderOriginParentCaptor.capture(), eq(VALID_USER_ID));
        then(itemRepository).should(never()).bulkRestoreRoot(anyList(), anyLong(), anyLong());
        assertThat(restoreUnderOriginParentCaptor.getValue()).containsExactlyInAnyOrder(101L, 102L, 103L);
        assertThat(output.restoreParentItemIds()).containsExactlyInAnyOrder(101L, 102L, 103L);
    }

    @Test
    void 상위_폴더중_하나라도_삭제된_조상이_잇으면_복원_실패로_분류한다() {
        // given
        final List<Long> restoreItemIds = List.of(101L, 102L, 103L);
        final List<HierarchyRelation> ancestors = getHierarchyRelations();
        given(hierarchyService.findAncestors(anySet())).willReturn(ancestors);

        // when
        final RestoreItemService.Output output = sut.restoreAll(VALID_USER_ID, restoreItemIds);

        // then
        assertThat(output.restoreFailItemIds()).containsExactly(101L);
        assertThat(output.restoreParentItemIds()).containsExactlyInAnyOrder(102L, 103L);
    }

    private static @NotNull List<HierarchyRelation> getHierarchyRelations() {
        final List<HierarchyItem> unavailableAncestors = List.of(
                new HierarchyItem(0L, ItemStatus.ACTIVE, 1),
                new HierarchyItem(10L, ItemStatus.PURGING, 2));
        final List<HierarchyItem> validAncestors = List.of(
                new HierarchyItem(0L, ItemStatus.ACTIVE, 1));
        final List<HierarchyRelation> ancestors = List.of(
                new HierarchyRelation(101L, unavailableAncestors),
                new HierarchyRelation(102L, validAncestors),
                new HierarchyRelation(103L, validAncestors));
        return ancestors;
    }

    @Test
    void 복원대상이_아닌_휴지통_처리된_조상이_있으면_루트로_복원한다() {
        // given
        final List<Long> restoreItemIds = List.of(100L, 101L);
        final List<HierarchyItem> containtrashedAncestor = List.of(
                new HierarchyItem(10L, ItemStatus.ACTIVE, 1),
                new HierarchyItem(1L, ItemStatus.TRASHED, 2));
        final List<HierarchyItem> activeAncestors = List.of(
                new HierarchyItem(10L, ItemStatus.ACTIVE, 1),
                new HierarchyItem(1L, ItemStatus.ACTIVE, 2));
        final List<HierarchyRelation> ancestors = List.of(
                new HierarchyRelation(100L, containtrashedAncestor),
                new HierarchyRelation(101L, activeAncestors));
        given(hierarchyService.findAncestors(anySet())).willReturn(ancestors);
        given(itemRepository.findRootId(VALID_USER_ID)).willReturn(1L);

        // when
        final RestoreItemService.Output output = sut.restoreAll(VALID_USER_ID, restoreItemIds);

        // then
        assertThat(output.restoreRootItemIds()).containsExactly(100L);
        assertThat(output.restoreParentItemIds()).containsExactly(101L);
        then(itemRepository).should().bulkRestoreRoot(List.of(100L), 1L, VALID_USER_ID);
        then(itemRepository).should().bulkRestore(List.of(101L), VALID_USER_ID);
    }

    @Test
    void 복원할_파일과_부모가_모두_복원대상이면_기존_부모_아래로_복원한다() {
        // given
        final long parentId = 100L;
        final long childId = 101L;

        final List<Long> restoreItemIds = List.of(childId, parentId);

        final List<HierarchyItem> parentAncestors = List.of(
                new HierarchyItem(0L, ItemStatus.TRASHED, 2),
                new HierarchyItem(10L, ItemStatus.ACTIVE, 1));

        final List<HierarchyItem> childAncestors = List.of(
                new HierarchyItem(0L, ItemStatus.TRASHED, 3),
                new HierarchyItem(10L, ItemStatus.ACTIVE, 2),
                new HierarchyItem(parentId, ItemStatus.TRASHED, 1));

        given(hierarchyService.findAncestors(anySet())).willReturn(List.of(
                new HierarchyRelation(parentId, parentAncestors),
                new HierarchyRelation(childId, childAncestors)));

        given(itemRepository.findRootId(anyLong())).willReturn(0L);

        // when
        final RestoreItemService.Output output = sut.restoreAll(VALID_USER_ID, restoreItemIds);

        // then
        assertThat(output.restoreParentItemIds()).containsExactlyInAnyOrder(childId);
        assertThat(output.restoreRootItemIds()).containsExactlyInAnyOrder(parentId);

    }

    @Test
    void 복원_목록이_비어있으면_INVALID_PARAM_예외를_던진다() {
        // given
        final ApiException exception = assertThrows(
                ApiException.class,
                () -> sut.restoreAll(VALID_USER_ID, List.of()));
        final CommonErrorCode errorCode = (CommonErrorCode) exception.getErrorCode();

        assertThat(errorCode).isEqualTo(CommonErrorCode.INVALID_PARAM);
        then(hierarchyService).shouldHaveNoInteractions();
        then(itemRepository).shouldHaveNoInteractions();

    }
}
