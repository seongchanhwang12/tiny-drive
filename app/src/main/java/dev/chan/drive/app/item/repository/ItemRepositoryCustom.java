package dev.chan.drive.app.item.repository;

import dev.chan.drive.app.item.domain.ItemName;

import java.util.Set;

public interface ItemRepositoryCustom {
  Set<ItemName> findNamesByParentId(long parentId);
}
