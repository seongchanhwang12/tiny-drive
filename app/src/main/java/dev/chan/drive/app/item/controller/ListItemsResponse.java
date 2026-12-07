package dev.chan.drive.app.item.controller;

import dev.chan.drive.app.item.domain.DriveItem;
import java.util.List;

public record ListItemsResponse(List<ItemSummaryResponse> items) {
  public static ListItemsResponse from(final List<DriveItem> items) {
    return new ListItemsResponse(items.stream().map(ItemSummaryResponse::from).toList());
  }
}
