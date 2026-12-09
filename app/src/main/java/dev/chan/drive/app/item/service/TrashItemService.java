package dev.chan.drive.app.item.service;

import dev.chan.drive.app.item.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TrashItemService {

    private final ItemRepository itemRepository;

    public void trashAll(long userId, List<Long> deleteItemIds) {
        if (deleteItemIds == null || deleteItemIds.isEmpty()) return;
        itemRepository.bulkTrash(deleteItemIds, userId);
    }
}
