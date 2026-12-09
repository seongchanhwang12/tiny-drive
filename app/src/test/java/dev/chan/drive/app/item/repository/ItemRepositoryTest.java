package dev.chan.drive.app.item.repository;

import dev.chan.drive.app.item.domain.DriveItem;
import dev.chan.drive.app.item.domain.ItemName;
import dev.chan.drive.app.item.domain.ItemStatus;
import dev.chan.drive.config.MysqlJpaTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@MysqlJpaTest
class ItemRepositoryTest {

    @Autowired
    ItemRepository itemRepository;

    @Autowired
    EntityManager em;

    @Test
    void active_상태의_항목을_trashed로_일괄_업데이트() {
        // given
        long userId = 99L;

        DriveItem activeItem1 = DriveItem.builder().driveId(1L).size(100L).mimeType("text/plain").name(ItemName.of("active1")).ownerId(userId).build();
        DriveItem activeItem2 = DriveItem.builder().driveId(1L).size(100L).mimeType("text/plain").name(ItemName.of("active2")).ownerId(userId).build();

        itemRepository.saveAll(List.of(activeItem1, activeItem2));

        List<Long> ids = List.of(activeItem1.getId(), activeItem2.getId());
        itemRepository.bulkTrash(ids, userId);

        em.flush();
        em.clear();

        // when
        List<DriveItem> results = itemRepository.findAllById(ids);

        // then
        results.forEach(i -> {
            assertThat(i.getStatus()).isEqualTo(ItemStatus.TRASHED);
        });
    }

    @Test
    void trash_상태의_아이템을_active_상태로_일괄_업데이트() {
        // given
        long userId = 99L;

        DriveItem activeItem1 = DriveItem.builder().status(ItemStatus.TRASHED)
                .driveId(1L)
                .size(100L)
                .mimeType("text/plain")
                .name(ItemName.of("active1"))
                .ownerId(userId).build();

        DriveItem activeItem2 = DriveItem.builder()
                .status(ItemStatus.TRASHED)
                .driveId(1L)
                .size(100L)
                .mimeType("text/plain")
                .name(ItemName.of("active2"))
                .ownerId(userId)
                .build();

        itemRepository.saveAll(List.of(activeItem1, activeItem2));

        List<Long> ids = List.of(activeItem1.getId(), activeItem2.getId());
        itemRepository.bulkUnTrash(ids, userId);

        em.flush();
        em.clear();

        // when
        List<DriveItem> results = itemRepository.findAllById(ids);

        // then
        results.forEach(i -> {
            assertThat(i.getStatus()).isEqualTo(ItemStatus.ACTIVE);
        });
    }


}