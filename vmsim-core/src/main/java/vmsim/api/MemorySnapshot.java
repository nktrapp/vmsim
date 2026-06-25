package vmsim.api;

import java.util.List;

public record MemorySnapshot(List<FrameView> frames, List<SwapItemView> swap) {
}
