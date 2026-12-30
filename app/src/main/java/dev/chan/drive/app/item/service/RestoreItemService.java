package dev.chan.drive.app.item.service;

import dev.chan.drive.app.hierarchy.HierarchyRelation;
import dev.chan.drive.app.hierarchy.HierarchyService;
import dev.chan.drive.app.item.domain.*;
import dev.chan.drive.app.item.repository.ItemRepository;
import dev.chan.drive.error.ApiException;
import dev.chan.drive.error.CommonErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RestoreItemService {

    private final HierarchyService hierarchyService;
    private final ItemRepository itemRepository;
    private final RestorePlacementPolicy restorePlacementPolicy;


    public static record Output(Long parentId, Long itemId, ItemStatus itemStatus, ItemName itemName) {

    }

    /**
     * 휴지통 항목을 복원한다.
     * 1. parent에 복원하는 조건
     * - 직계 부모가 휴지통에 있고 복원 대상애 포함되어 있을 때
     * - 조상이 모두 활성 상태 일 때
     * <p>
     * 2. 실패 조건
     * - 조상 디렉토리중 하나라도 삭제중일 때
     * - 복원하려는 파일이 이미 복원된 상태일 때
     * <p>
     * 3. root에 복원하는 조건
     * - 부모가 복원 대상에 포함되어 있지 않지만 휴지통에 있을 때
     *
     */
    @Transactional
    public RestorePlacementDecision restoreAll(final long userId, final List<Long> restoreItemIds) {
        if (!isValid(restoreItemIds)) throw new ApiException(CommonErrorCode.INVALID_PARAM);
        final List<HierarchyRelation> relations = hierarchyService.findAncestors(new HashSet<>(restoreItemIds));
        final RestorePlacementDecision decision = restorePlacementPolicy.decidePlacements(relations);

        if (!decision.underRoot().isEmpty()) {
            final Long rootId = itemRepository.findRootId(userId);
            itemRepository.bulkRestoreRoot(decision.underRoot(), rootId, userId);
        }

        if (!decision.underOriginalParent().isEmpty()) {
            itemRepository.bulkRestore(decision.underOriginalParent(), userId);
        }

        return decision;
    }

    @Transactional
    public Output restore(final Long userId, final Long itemId) {
        final DriveItem driveItem = itemRepository.findById(itemId)
                .orElseThrow(() -> new ApiException(CommonErrorCode.NOT_FOUND, "file not found"));

        driveItem.restore();
        return new Output(driveItem.getParentId(), driveItem.getId(), driveItem.getStatus(), driveItem.getName());
    }

    private boolean isValid(final List<Long> itemIds) {
        return !(itemIds == null || itemIds.isEmpty());
    }
}
