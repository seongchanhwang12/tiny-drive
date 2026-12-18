package dev.chan.drive.app.item.domain;

import dev.chan.drive.app.hierarchy.HierarchyItem;
import dev.chan.drive.app.hierarchy.HierarchyRelation;
import dev.chan.drive.app.hierarchy.HierarchyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class RestorePlacementPolicyTest {

    @InjectMocks
    RestorePlacementPolicy sut;

    @Mock
    HierarchyService hierarchyService;

    @Test
    void 조상이_모두_활성상태이면_기존_부모로_분류한다() {
        // given
        final List<Long> restoreItemIds = List.of(101L, 102L);
        given(hierarchyService.findAncestors(anySet())).willReturn(List.of(
                new HierarchyRelation(
                        new HierarchyItem(101L, 1L, ItemStatus.TRASHED, 0),
                        List.of(new HierarchyItem(1L, 0L, ItemStatus.ACTIVE, 1))),
                new HierarchyRelation(
                        new HierarchyItem(102L, 1L, ItemStatus.TRASHED, 0),
                        List.of(new HierarchyItem(1L, 0L, ItemStatus.ACTIVE, 1)))));

        // when
        final RestorePlacementDecision result = sut.decidePlacements(restoreItemIds);

        // then
        assertThat(result.underOriginalParent()).containsExactlyInAnyOrder(101L, 102L);
        assertThat(result.underRoot()).isEmpty();
        assertThat(result.failed()).isEmpty();
        then(hierarchyService).should().findAncestors(anySet());
    }

    @Test
    void 조상중_PURGING_상태가_있으면_실패로_분류한다() {
        // given
        final List<Long> restoreItemIds = List.of(101L, 102L);
        given(hierarchyService.findAncestors(anySet())).willReturn(List.of(
                new HierarchyRelation(
                        new HierarchyItem(101L, 10L, ItemStatus.TRASHED, 0),
                        List.of(
                                new HierarchyItem(1L, 0L, ItemStatus.ACTIVE, 1),
                                new HierarchyItem(10L, 1L, ItemStatus.PURGING, 2))),
                new HierarchyRelation(
                        new HierarchyItem(102L, 1L, ItemStatus.TRASHED, 0),
                        List.of(new HierarchyItem(1L, 0L, ItemStatus.ACTIVE, 1)))));

        // when
        final RestorePlacementDecision result = sut.decidePlacements(restoreItemIds);

        // then
        assertThat(result.failed()).containsExactly(101L);
        assertThat(result.underOriginalParent()).containsExactly(102L);
        assertThat(result.underRoot()).isEmpty();
    }

    @Test
    void 복원대상이_아닌_TRASHED_조상이_있으면_루트로_분류한다() {
        // given
        final List<Long> restoreItemIds = List.of(100L, 101L);
        given(hierarchyService.findAncestors(anySet())).willReturn(List.of(
                new HierarchyRelation(new HierarchyItem(100L, 10L, ItemStatus.TRASHED, 0), List.of(
                        new HierarchyItem(10L, 100L, ItemStatus.ACTIVE, 1),
                        new HierarchyItem(1L, 10L, ItemStatus.TRASHED, 2))),
                new HierarchyRelation(new HierarchyItem(101L, 10L, ItemStatus.TRASHED, 0), List.of(
                        new HierarchyItem(10L, 1L, ItemStatus.ACTIVE, 1),
                        new HierarchyItem(1L, 0L, ItemStatus.ACTIVE, 2)))));

        // when
        final RestorePlacementDecision result = sut.decidePlacements(restoreItemIds);

        // then
        assertThat(result.underRoot()).containsExactly(100L);
        assertThat(result.underOriginalParent()).containsExactly(101L);
        assertThat(result.failed()).isEmpty();
    }

    @Test
    void 부모와_자식이_모두_복원대상이면_자식은_기존_부모에_부모는_루트로_분류한다() {
        // given
        final long parentId = 100L;
        final long childId = 101L;
        final List<Long> restoreItemIds = List.of(childId, parentId);
        given(hierarchyService.findAncestors(anySet())).willReturn(List.of(
                new HierarchyRelation(
                        new HierarchyItem(parentId, 10L, ItemStatus.TRASHED, 0),
                        List.of(
                                new HierarchyItem(0L, 0L, ItemStatus.TRASHED, 2),
                                new HierarchyItem(10L, 1L, ItemStatus.ACTIVE, 1))),
                new HierarchyRelation(
                        new HierarchyItem(childId, parentId, ItemStatus.TRASHED, 0),
                        List.of(
                                new HierarchyItem(0L, 0L, ItemStatus.TRASHED, 3),
                                new HierarchyItem(10L, 1L, ItemStatus.ACTIVE, 2),
                                new HierarchyItem(parentId, 10L, ItemStatus.TRASHED, 1)))));

        // when
        final RestorePlacementDecision result = sut.decidePlacements(restoreItemIds);

        // then
        assertThat(result.underOriginalParent()).containsExactly(childId);
        assertThat(result.underRoot()).containsExactly(parentId);
        assertThat(result.failed()).isEmpty();
    }
}
