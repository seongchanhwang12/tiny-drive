package dev.chan.drive.app.item.service;

import dev.chan.drive.app.hierarchy.HierarchyItem;
import dev.chan.drive.app.hierarchy.HierarchyRelation;
import dev.chan.drive.app.hierarchy.HierarchyService;
import dev.chan.drive.app.item.domain.ItemStatus;
import dev.chan.drive.app.item.repository.ItemRepository;
import dev.chan.drive.error.ApiException;
import dev.chan.drive.error.CommonErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RestoreItemService {

    private final ItemRepository itemRepository;
    private final HierarchyService hierarchyService;

    public record Output(List<Long> restoreParentItemIds,
                         List<Long> restoreRootItemIds,
                         List<Long> restoreFailItemIds) {
    }

    /**
     * 휴지통 항목을 복원한다.
     * 1. parent에 복원하는 조건
     * - 직계 부모가 휴지통에 있고 복원 대상애 포함되어 있을 때
     * - 조상이 모두 활성 상태 일 때
     * <p>
     * 2. 실패 조건
     * - 조상 디렉토리중 하나라도 삭제중일 때
     * <p>
     * 3. root에 복원하는 조건
     * - 위 경우를 제외한 나머지 케이스
     *
     */
    public Output restoreAll(final long userId, final List<Long> restoreItemIds) {
        if (!isValid(restoreItemIds)) throw new ApiException(CommonErrorCode.INVALID_PARAM);

        final List<HierarchyRelation> ancestors = hierarchyService.findAncestors(new HashSet<>(restoreItemIds));
        final List<Long> restoreUnderOriginalParent = new ArrayList<>();
        final List<Long> restoreUnderRoot = new ArrayList<>();
        final List<Long> restoreFail = new ArrayList<>();

        for (final HierarchyRelation ancestor : ancestors) {
            final long baseItemId = ancestor.baseItemId();
            final List<HierarchyItem> parents = ancestor.hierarchyItems();

            if (ancestor.existsUnavailableParent()) {
                restoreFail.add(baseItemId);
                continue;
            }

            boolean isRestoreUnderParent = parents.stream().allMatch(p -> p.status() == ItemStatus.ACTIVE)
                    || parents.stream().anyMatch(p -> p.depth() == 1
                    && p.status() == ItemStatus.TRASHED
                    && restoreItemIds.contains(p.itemId()));

            if (isRestoreUnderParent) {
                restoreUnderOriginalParent.add(baseItemId);
            } else {
                restoreUnderRoot.add(baseItemId);
            }
        }

        if (!restoreUnderRoot.isEmpty()) {
            final Long rootId = itemRepository.findRootId(userId);
            itemRepository.bulkRestoreRoot(restoreUnderRoot, rootId, userId);
        }

        if (!restoreUnderOriginalParent.isEmpty()) {
            itemRepository.bulkRestore(restoreUnderOriginalParent, userId);
        }

        return new Output(restoreUnderOriginalParent, restoreUnderRoot, restoreFail);
    }

    private boolean isValid(final List<Long> itemIds) {
        return !(itemIds == null || itemIds.isEmpty());
    }
}
