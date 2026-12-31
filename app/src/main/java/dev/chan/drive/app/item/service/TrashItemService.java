package dev.chan.drive.app.item.service;

import dev.chan.drive.app.item.domain.DriveItem;
import dev.chan.drive.app.item.repository.ItemRepository;
import dev.chan.drive.error.ApiException;
import dev.chan.drive.error.CommonErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TrashItemService {

    private final ItemRepository itemRepository;

    @Transactional
    public void trashAll(final long userId, final List<Long> deleteItemIds) {
        if (deleteItemIds == null || deleteItemIds.isEmpty()) return;
        itemRepository.bulkTrash(deleteItemIds, userId);
    }

    @Transactional
    public void trash(final Long userId, final long itemId) {
        final DriveItem driveItem = itemRepository.findById(itemId)
                .orElseThrow(() -> new ApiException(CommonErrorCode.NOT_FOUND));

        driveItem.moveToTrash();
    }
}
