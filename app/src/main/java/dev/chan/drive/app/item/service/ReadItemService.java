package dev.chan.drive.app.item.service;

import dev.chan.drive.app.item.domain.DriveItem;
import dev.chan.drive.app.item.repository.ItemRepository;
import dev.chan.drive.error.ApiException;
import dev.chan.drive.error.CommonErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReadItemService {

  private final ItemRepository itemRepository;
  private final ParentFolderResolver parentFolderResolver;

  @Transactional(readOnly = true)
  public List<DriveItem> list(final long userId, final long parentId) {
    final DriveItem parent = parentFolderResolver.resolve(parentId, userId);
    return itemRepository.findVisibleChildren(parent.getId(), userId);
  }

  @Transactional(readOnly = true)
  public DriveItem get(final long userId, final long itemId) {
    return itemRepository
        .findByIdAndOwnerId(itemId, userId)
        .orElseThrow(() -> new ApiException(CommonErrorCode.NOT_FOUND, "itemId = " + itemId));
  }
}
