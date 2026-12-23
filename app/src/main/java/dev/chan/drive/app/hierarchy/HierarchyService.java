package dev.chan.drive.app.hierarchy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class HierarchyService {
    private final HierarchyRepository hierarchyRepository;

    public List<HierarchyRelation> findAncestors(final Set<Long> itemIds) {
        final var hierarchy = new Hierarchy(hierarchyRepository.findSelfAndAncestors(itemIds));
        return itemIds.stream()
                .map(hierarchy::relationsOf)
                .toList();
    }

}
