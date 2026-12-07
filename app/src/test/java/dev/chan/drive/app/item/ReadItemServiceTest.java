package dev.chan.drive.app.item;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import dev.chan.drive.app.item.domain.DriveItem;
import dev.chan.drive.app.item.repository.ItemRepository;
import dev.chan.drive.app.item.service.ParentFolderResolver;
import dev.chan.drive.app.item.service.ReadItemService;
import dev.chan.drive.error.ApiException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadItemServiceTest {

  @Mock ItemRepository itemRepository;
  @Mock ParentFolderResolver parentFolderResolver;
  @InjectMocks ReadItemService readItemService;

  @Test
  void 지정한_부모의_직접_자식만_목록으로_반환한다() {
    final DriveItem parent = DriveItemFixture.folderWithId(10L, 1L, 24L);
    final DriveItem child = DriveItemFixture.file(10L, "memo.txt", 24L);
    given(parentFolderResolver.resolve(10L, 24L)).willReturn(parent);
    given(itemRepository.findVisibleChildren(parent.getId(), 24L)).willReturn(List.of(child));

    assertThat(readItemService.list(24L, 10L)).containsExactly(child);
  }

  @Test
  void 다른_사용자_소유_아이템은_상세_조회에서_찾을_수_없다() {
    given(itemRepository.findByIdAndOwnerId(7L, 24L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> readItemService.get(24L, 7L)).isInstanceOf(ApiException.class);
  }
}
