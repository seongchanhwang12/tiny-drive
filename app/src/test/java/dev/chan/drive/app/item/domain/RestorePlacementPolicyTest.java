package dev.chan.drive.app.item.domain;

import dev.chan.drive.app.hierarchy.HierarchyItem;
import dev.chan.drive.app.hierarchy.HierarchyRelation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RestorePlacementPolicyTest {

    private final RestorePlacementPolicy sut = new RestorePlacementPolicy();

    @Test
    void 조상이_모두_활성상태이면_기존_부모로_분류한다() {
        // given
        final var relations = List.of(
                new HierarchyRelation(new HierarchyItem(101L, 1L, ItemStatus.TRASHED),
                        List.of(new HierarchyItem(1L, 0L, ItemStatus.ACTIVE))),
                new HierarchyRelation(new HierarchyItem(102L, 1L, ItemStatus.TRASHED),
                        List.of(new HierarchyItem(1L, 0L, ItemStatus.ACTIVE))));

        // when
        final var result = sut.decidePlacements(relations);

        // then
        assertThat(result.underOriginalParent()).containsExactlyInAnyOrder(101L, 102L);
        assertThat(result.underRoot()).isEmpty();
        assertThat(result.failed()).isEmpty();
    }

    @Test
    void PURGING_조상이_있으면_실패로_분류한다() {
        // given
        final var relations = List.of(
                new HierarchyRelation(new HierarchyItem(101L, 10L, ItemStatus.TRASHED), List.of(
                        new HierarchyItem(10L, 1L, ItemStatus.PURGING),
                        new HierarchyItem(1L, 0L, ItemStatus.ACTIVE))));

        // when
        final var result = sut.decidePlacements(relations);

        // then
        assertThat(result.failed()).containsExactly(101L);
        assertThat(result.underOriginalParent()).isEmpty();
        assertThat(result.underRoot()).isEmpty();
    }

    @Test
    void 복원대상이_아닌_TRASHED_조상이_있으면_루트로_분류한다() {
        // given
        final var relations = List.of(new HierarchyRelation(
                new HierarchyItem(100L, 10L, ItemStatus.TRASHED),
                List.of(new HierarchyItem(10L, 1L, ItemStatus.ACTIVE),
                        new HierarchyItem(1L, 0L, ItemStatus.TRASHED))));

        // when
        final var result = sut.decidePlacements(relations);

        // then
        assertThat(result.underRoot()).containsExactly(100L);
        assertThat(result.underOriginalParent()).isEmpty();
        assertThat(result.failed()).isEmpty();
    }

    @Test
    void 타겟과_직계_부모가_모두_복원대상이면_부모는_루트로_타겟은_부모아래로_분류한다() {
        // given
        final var target = new HierarchyItem(101L, 100L, ItemStatus.TRASHED);
        final var parent = new HierarchyItem(100L, 10L, ItemStatus.TRASHED);
        final var ancestor = new HierarchyItem(10L, 1L, ItemStatus.ACTIVE);
        final var trashedAncestor = new HierarchyItem(1L, 0L, ItemStatus.TRASHED);
        final var relations = List.of(
                new HierarchyRelation(parent, List.of(ancestor, trashedAncestor)),
                new HierarchyRelation(target, List.of(parent, ancestor, trashedAncestor)));

        // when
        final var result = sut.decidePlacements(relations);

        // then
        assertThat(result.underRoot()).containsExactly(parent.id());
        assertThat(result.underOriginalParent()).containsExactly(target.id());
        assertThat(result.failed()).isEmpty();
    }

    @Test
    void 복원대상이_이미_활성이면_실패로_분류한다() {
        // given
        final var relation = new HierarchyRelation(
                new HierarchyItem(101L, 1L, ItemStatus.ACTIVE),
                List.of(new HierarchyItem(1L, 0L, ItemStatus.ACTIVE)));

        // when
        final var result = sut.decidePlacements(List.of(relation));

        // then
        assertThat(result.failed()).containsExactly(101L);
        assertThat(result.underRoot()).isEmpty();
        assertThat(result.underOriginalParent()).isEmpty();
    }
}
