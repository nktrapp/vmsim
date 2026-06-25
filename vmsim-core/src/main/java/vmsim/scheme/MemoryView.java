package vmsim.scheme;

import java.util.List;
import java.util.Optional;
import vmsim.domain.paging.ResidentKey;

public record MemoryView(List<FrameSlot> frames, List<ResidentKey> swap) {

    public record FrameSlot(int index, Optional<ResidentKey> occupant, boolean valid,
                            boolean referenced) {}
}
