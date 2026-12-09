package dev.chan.drive.app.item.repository;

import dev.chan.drive.app.item.domain.DriveItem;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<DriveItem, Long>, ItemRepositoryCustom {
    Optional<DriveItem> findByDriveIdAndParentIdIsNull(final Long driveId);

    Optional<DriveItem> findByIdAndOwnerId(final Long id, final Long ownerId);

    void bulkTrash(List<Long> trashItemIds, long userId);

    void bulkUnTrash(List<Long> unTrashItemIds, long userId);
}
