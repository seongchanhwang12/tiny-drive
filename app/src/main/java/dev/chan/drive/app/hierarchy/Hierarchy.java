package dev.chan.drive.app.hierarchy;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Hierarchy {

    private final Map<Long, HierarchyItem> items;

    public Hierarchy(final Collection<HierarchyItem> items) {
        this.items = items.stream().collect(Collectors.toUnmodifiableMap(
                HierarchyItem::id,
                Function.identity(),
                (first, second) -> first));
    }

    public HierarchyRelation relationsOf(final Long itemId) {
        final HierarchyItem item = getItem(itemId);
        return new HierarchyRelation(item, findAncestors(item));
    }

    private List<HierarchyItem> findAncestors(final HierarchyItem item) {
        final List<HierarchyItem> ancestors = new ArrayList<>();
        final HashSet<HierarchyItem> visited = new HashSet<>();

        HierarchyItem current = item;

        while (!current.isRoot()) {
            if (!visited.add(current)) {
                throw new IllegalArgumentException("Circular hierarchy detected");
            }

            current = getItem(current.parentId());
            ancestors.add(current);
        }

        return ancestors;
    }

    private HierarchyItem getItem(final Long itemId) {
        final HierarchyItem item = items.get(itemId);

        if (item == null) {
            throw new IllegalArgumentException("Item not found: " + itemId);
        }

        return item;

    }

}
