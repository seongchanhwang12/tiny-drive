package dev.chan.drive.app.item.controller;

import dev.chan.drive.app.item.domain.DriveItem;
import dev.chan.drive.app.item.service.CreateItemService;
import dev.chan.drive.app.item.service.ReadItemService;
import dev.chan.drive.app.item.service.RestoreItemService;
import dev.chan.drive.app.item.service.TrashItemService;

import static dev.chan.drive.app.item.service.CreateItemService.*;

import dev.chan.drive.app.auth.domain.Principal;
import dev.chan.drive.app.user.service.RegisterUserUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/api/v1/items")
@RestController
@RequiredArgsConstructor
public class ItemController {

    private final CreateItemService createItemService;
    private final ReadItemService readItemService;
    private final RestoreItemService restoreItemService;
    private final TrashItemService trashItemService;
    private final RegisterUserUseCase registerUserUseCase;

    @GetMapping
    public ResponseEntity<ListItemsResponse> list(
            @AuthenticationPrincipal final Principal principal,
            @RequestParam @Positive final long parentId) {
        return ResponseEntity.ok(
                ListItemsResponse.from(readItemService.list(principal.userId(), parentId)));
    }

    @GetMapping("/{itemId}")
    public ResponseEntity<GetItemResponse> get(
            @AuthenticationPrincipal final Principal principal, @PathVariable final long itemId) {
        return ResponseEntity.ok(GetItemResponse.from(readItemService.get(principal.userId(), itemId)));
    }

    @PostMapping
    public ResponseEntity<Object> create(
            @AuthenticationPrincipal final Principal principal,
            @RequestBody @Valid final CreateItemRequest request) {

        final CreateItemResponse response =
                CreateItemResponse.from(
                        createItemService.create(
                                principal.userId(),
                                new Input(
                                        request.parentId(),
                                        request.fileName(),
                                        request.mimeType(),
                                        request.fileSize())));

        return ResponseEntity.ok().body(response);
    }

    @PostMapping("/restorations")
    public ResponseEntity<Object> restoreAll(
            @AuthenticationPrincipal final Principal principal,
            @RequestBody @Valid final RestoreItemsRequest request) {

        return ResponseEntity.ok().body(restoreItemService.restoreAll(principal.userId(), request.itemIds()));
    }

    @PostMapping("/trashing")
    public ResponseEntity<Void> trashAll(
            @AuthenticationPrincipal final Principal principal,
            @RequestBody @Valid final TrashItemsRequest request) {
        trashItemService.trashAll(principal.userId(), request.itemIds());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{itemId}/trashing")
    public ResponseEntity<?> trash(@AuthenticationPrincipal final Principal principal,
                                   @PathVariable final long itemId) {

        trashItemService.trash(principal.userId(), itemId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{itemId}/restorations")
    public ResponseEntity<?> restore(@AuthenticationPrincipal final Principal principal,
                                     @PathVariable final long itemId) {


        return ResponseEntity.ok().body(restoreItemService.restore(principal.userId(), itemId));
    }
}
