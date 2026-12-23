package dev.chan.drive.app.item.domain;

import java.util.List;

public record RestorePlacementDecision(List<Long> underOriginalParent,
                                       List<Long> underRoot,
                                       List<Long> failed) {
}
