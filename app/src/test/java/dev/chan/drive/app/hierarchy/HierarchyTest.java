package dev.chan.drive.app.hierarchy;

import dev.chan.drive.app.item.domain.ItemStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HierarchyTest {

    @Test
    void 주어진_항목의_조상계층을_조회한다() {
        // given
        var root = new HierarchyItem(0L, null, ItemStatus.ACTIVE);
        var ancestor = new HierarchyItem(1L, 0L, ItemStatus.ACTIVE);
        var parent = new HierarchyItem(10L, 1L, ItemStatus.ACTIVE);
        var sub = new HierarchyItem(100L, 10L, ItemStatus.ACTIVE);
        var hierarchy = new Hierarchy(List.of(root, ancestor, parent, sub));

        // when
        HierarchyRelation result = hierarchy.relationsOf(100L);

        // then
        assertThat(result.target()).isEqualTo(sub);
        assertThat(result.hierarchyItems()).containsExactlyInAnyOrder(parent, root, ancestor);
    }


    @Test
    void 대상_항목이_없으면_예외를_던진다() {
        var hierarchy = new Hierarchy(List.of());

        assertThatThrownBy(() -> hierarchy.relationsOf(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Item not found: 1");
    }

    /**
     * root 폴더는 회원가입시 필수적으로 생성되어야 하므로 항상 존재한다.
     */
    @Test
    void 조상항목이_없으면_예외를_던진다() {
        var hierarchy = new Hierarchy(List.of(
                new HierarchyItem(1L, 2L, ItemStatus.ACTIVE)
        ));

        assertThatThrownBy(() -> hierarchy.relationsOf(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Item not found: 2");
    }


    @Test
    void 계층_탐색중_순환이_발생하면_예외를_던진다() {
        // given
        var ancestor = new HierarchyItem(10L, 1L, ItemStatus.ACTIVE);
        var sameOne = new HierarchyItem(1L, 10L, ItemStatus.ACTIVE);

        // when
        var hierarchy = new Hierarchy(List.of(ancestor, sameOne));

        // then
        assertThatThrownBy(() -> hierarchy.relationsOf(10L))
                .isInstanceOf(IllegalArgumentException.class);

    }


}