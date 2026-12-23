package dev.chan.drive.app.hierarchy;

import dev.chan.drive.app.item.domain.ItemStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class HierarchyServiceTest {

    @Mock
    HierarchyRepository hierarchyRepository;

    @InjectMocks
    HierarchyService sut;

    @Test
    void 주어진_항목의_계층관계를_반환한다() {
        // given
        final var itemIds = Set.of(1000L);
        final var root = new HierarchyItem(1L, null, ItemStatus.ACTIVE);
        final var ancestor = new HierarchyItem(10L, 1L, ItemStatus.ACTIVE);
        final var parent = new HierarchyItem(100L, 10L, ItemStatus.TRASHED);
        final var target = new HierarchyItem(1000L, 100L, ItemStatus.TRASHED);

        given(hierarchyRepository.findSelfAndAncestors(itemIds))
                .willReturn(List.of(target, parent, ancestor, root));

        // when
        final var results = sut.findAncestors(itemIds);

        // then
        HierarchyRelation result = results.getFirst();
        assertThat(result.target()).isEqualTo(target);
        assertThat(result.hierarchyItems()).containsExactlyInAnyOrder(parent, ancestor, root);
        assertThat(result.hierarchyItems()).doesNotContain(target);
    }

}
