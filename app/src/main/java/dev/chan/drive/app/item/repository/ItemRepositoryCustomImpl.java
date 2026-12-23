package dev.chan.drive.app.item.repository;

import dev.chan.drive.app.item.domain.DriveItem;
import dev.chan.drive.app.item.domain.ItemStatus;
import dev.chan.drive.app.item.domain.QDriveItem;
import dev.chan.drive.app.item.domain.ItemName;

import com.querydsl.jpa.impl.JPAQueryFactory;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class ItemRepositoryCustomImpl implements ItemRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public Set<ItemName> findNamesByParentId(final long parentId) {
        final QDriveItem item = QDriveItem.driveItem;

        return queryFactory
                .select(item.name.value)
                .from(item)
                .where(item.parentId.eq(parentId))
                .fetch()
                .stream()
                .map(ItemName::of)
                .collect(Collectors.toCollection(HashSet::new));
    }

    @Override
    public List<DriveItem> findVisibleChildren(final long parentId, final long ownerId) {
        final QDriveItem item = QDriveItem.driveItem;
        return queryFactory
                .selectFrom(item)
                .where(item.parentId.eq(parentId), item.ownerId.eq(ownerId), item.status.eq(ItemStatus.ACTIVE))
                .orderBy(item.id.asc())
                .fetch();
    }

    @Override
    public long bulkTrash(List<Long> deleteItemIds, long userId) {
        final QDriveItem item = QDriveItem.driveItem;
        return queryFactory
                .update(item)
                .set(item.status, ItemStatus.TRASHED)
                .set(item.lastModifiedAt, LocalDateTime.now())
                .set(item.lastModifiedBy, userId)
                .where(
                        item.ownerId.eq(userId),
                        item.status.eq(ItemStatus.ACTIVE),
                        item.id.in(deleteItemIds)
                )
                .execute();


    }

    @Override
    public long bulkRestore(List<Long> restoreItemIds, long userId) {
        final QDriveItem item = QDriveItem.driveItem;
        return queryFactory
                .update(item)
                .set(item.status, ItemStatus.ACTIVE)
                .set(item.lastModifiedAt, LocalDateTime.now())
                .set(item.lastModifiedBy, userId)
                .where(
                        item.ownerId.eq(userId),
                        item.status.eq(ItemStatus.TRASHED),
                        item.id.in(restoreItemIds)
                )
                .execute();
    }

    @Override
    public long bulkRestoreRoot(List<Long> restoreItemIds, long rootId, long userId) {
        final QDriveItem item = QDriveItem.driveItem;
        return queryFactory
                .update(item)
                .set(item.status, ItemStatus.ACTIVE)
                .set(item.lastModifiedAt, LocalDateTime.now())
                .set(item.lastModifiedBy, userId)
                .set(item.parentId, rootId)
                .where(
                        item.ownerId.eq(userId),
                        item.status.eq(ItemStatus.TRASHED),
                        item.id.in(restoreItemIds)
                )
                .execute();
    }

    @Override
    public Long findRootId(long userId) {
        final QDriveItem item = QDriveItem.driveItem;
        return queryFactory
                .select(item.id)
                .from(item)
                .where(
                        item.ownerId.eq(userId),
                        item.parentId.isNull()
                ).fetchOne();
    }
}
