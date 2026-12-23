package dev.chan.drive.app.hierarchy;

import dev.chan.drive.app.item.DriveItemFixture;
import dev.chan.drive.app.item.domain.DriveItem;
import dev.chan.drive.app.item.domain.ItemName;
import dev.chan.drive.app.item.repository.ItemRepository;
import dev.chan.drive.config.MysqlJpaTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@MysqlJpaTest
@Import(HierarchyRepository.class)
class HierarchyRepositoryTest {

    @Test
    void 루트를_직접_조회하면_요청한_루트만_반환한다(
            @Autowired final ItemRepository items,
            @Autowired final HierarchyRepository repository) {
        // given
        final var roots = items.saveAllAndFlush(List.of(
                DriveItem.createRoot(1L, 99L),
                DriveItem.createRoot(2L, 99L),
                DriveItem.createRoot(3L, 99L),
                DriveItem.createRoot(4L, 99L)));
        final var ids = roots.stream().limit(3).map(DriveItem::getId).toList();

        // when
        final var result = repository.findSelfAndAncestors(ids);

        // then
        assertThat(result).extracting(HierarchyItem::id).containsExactlyInAnyOrderElementsOf(ids);
        assertThat(result).extracting(HierarchyItem::parentId).containsOnlyNulls();
    }

    @Test
    void 파일을_조회하면_루트를_포함해_자신과_모든_조상을_반환한다(
            @Autowired final ItemRepository items,
            @Autowired final HierarchyRepository repository) {
        // given
        final long ownerId = 99L;
        final var root = items.save(DriveItem.createRoot(1L, ownerId));
        final var folder = items.save(DriveItemFixture.folder(root.getId(), "docs", ownerId));
        final var subfolder = items.save(DriveItemFixture.folder(folder.getId(), "notes", ownerId));
        final var file = items.saveAndFlush(DriveItem.createUnder(
                subfolder, ItemName.of("note.txt"), "note-key", "text/plain", 10L, ownerId));

        // when
        final var result = repository.findSelfAndAncestors(List.of(file.getId()));

        // then
        assertThat(result).extracting(HierarchyItem::id)
                .containsExactlyInAnyOrder(file.getId(), subfolder.getId(), folder.getId(), root.getId());
    }
}
