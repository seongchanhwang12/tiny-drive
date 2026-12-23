package dev.chan.drive.app.item.domain;

import dev.chan.drive.app.hierarchy.HierarchyItem;
import dev.chan.drive.app.hierarchy.HierarchyRelation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RestorePlacementPolicy {

    public RestorePlacementDecision decidePlacements(
            final List<HierarchyRelation> relations) {

        final List<Long> restoreUnderOriginalParent = new ArrayList<>();
        final List<Long> restoreUnderRoot = new ArrayList<>();
        final List<Long> restoreFail = new ArrayList<>();

        final List<Long> restoreItemIds = relations.stream()
                .map(r -> r.target().id())
                .toList();

        for (final HierarchyRelation relation : relations) {
            final long baseItemId = relation.target().id();
            final List<HierarchyItem> ancestors = relation.hierarchyItems();

            if (relation.existsUnavailableParent() || relation.isTargetActive()) {
                restoreFail.add(baseItemId);
                continue;
            }

            final boolean isRestoreUnderParent = ancestors.stream().allMatch(p -> p.status() == ItemStatus.ACTIVE)
                    || ancestors.stream().anyMatch(a -> Objects.equals(a.id(), relation.target().parentId())
                    && a.status() == ItemStatus.TRASHED
                    && restoreItemIds.contains(a.id()));

            if (isRestoreUnderParent) {
                restoreUnderOriginalParent.add(baseItemId);
            } else {
                restoreUnderRoot.add(baseItemId);
            }
        }
        return new RestorePlacementDecision(restoreUnderOriginalParent, restoreUnderRoot, restoreFail);

    }
}
