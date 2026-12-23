package dev.chan.drive.app.hierarchy;

import dev.chan.drive.app.item.domain.ItemStatus;

public record HierarchyItem(long id, Long parentId, ItemStatus status) {
    public boolean isRoot() {
        return parentId == null;
    }
}
