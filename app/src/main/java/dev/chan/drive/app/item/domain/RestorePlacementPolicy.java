package dev.chan.drive.app.item.domain;

import dev.chan.drive.app.hierarchy.HierarchyItem;
import dev.chan.drive.app.hierarchy.HierarchyRelation;
import dev.chan.drive.app.hierarchy.HierarchyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Component
@RequiredArgsConstructor
public class RestorePlacementPolicy {

    private final HierarchyService hierarchyService;

    public RestorePlacementDecision decidePlacements(final List<Long> restoreItemIds) {
        final List<HierarchyRelation> relations = hierarchyService.findAncestors(new HashSet<>(restoreItemIds));
        final List<Long> restoreUnderOriginalParent = new ArrayList<>();
        final List<Long> restoreUnderRoot = new ArrayList<>();
        final List<Long> restoreFail = new ArrayList<>();

        for (final HierarchyRelation relation : relations) {
            final long baseItemId = relation.baseItemId();
            final List<HierarchyItem> ancestors = relation.hierarchyItems();

            if (relation.existsUnavailableParent()) {
                restoreFail.add(baseItemId);
                continue;
            }

            final boolean isRestoreUnderParent = ancestors.stream().allMatch(p -> p.status() == ItemStatus.ACTIVE)
                    || ancestors.stream().anyMatch(a -> a.depth() == 1
                    && a.status() == ItemStatus.TRASHED
                    && restoreItemIds.contains(a.itemId()));

            if (isRestoreUnderParent) {
                restoreUnderOriginalParent.add(baseItemId);
            } else {
                restoreUnderRoot.add(baseItemId);
            }
        }
        return new RestorePlacementDecision(restoreUnderOriginalParent, restoreUnderRoot, restoreFail);

    }
}
