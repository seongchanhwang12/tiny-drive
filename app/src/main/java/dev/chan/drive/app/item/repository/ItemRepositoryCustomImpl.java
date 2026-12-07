package dev.chan.drive.app.item.repository;

import dev.chan.drive.app.item.domain.DriveItem;
import dev.chan.drive.app.item.domain.QDriveItem;
import dev.chan.drive.app.item.domain.ItemName;

import com.querydsl.jpa.impl.JPAQueryFactory;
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
        .where(item.parentId.eq(parentId), item.ownerId.eq(ownerId), item.trashed.isFalse())
        .orderBy(item.id.asc())
        .fetch();
  }
}
