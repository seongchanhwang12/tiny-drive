package dev.chan.drive.app.item.repository;

import dev.chan.drive.app.item.domain.ItemName;
import dev.chan.drive.app.item.domain.DriveItem;

import java.util.List;
import java.util.Set;

public interface ItemRepositoryCustom {
    Set<ItemName> findNamesByParentId(final long parentId);

    List<DriveItem> findVisibleChildren(final long parentId, final long ownerId);

    void bulkTrash(List<Long> deleteItemIds, long userId);

    void bulkUnTrash(List<Long> ids, long userId);

}
