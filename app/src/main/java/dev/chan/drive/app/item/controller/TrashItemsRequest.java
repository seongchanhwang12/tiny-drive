package dev.chan.drive.app.item.controller;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record TrashItemsRequest(@NotEmpty List<Long> itemIds) {
}
