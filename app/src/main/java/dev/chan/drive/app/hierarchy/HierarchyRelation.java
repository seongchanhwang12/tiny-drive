package dev.chan.drive.app.hierarchy;

import dev.chan.drive.app.item.domain.ItemStatus;

import java.util.List;

public record HierarchyRelation(HierarchyItem target, List<HierarchyItem> hierarchyItems) {

    public boolean isTargetActive() {
        return target.status() == ItemStatus.ACTIVE;
    }

    public boolean existsUnavailableParent() {
        return hierarchyItems.stream().anyMatch(h -> h.status() == ItemStatus.PURGING);
    }

}
