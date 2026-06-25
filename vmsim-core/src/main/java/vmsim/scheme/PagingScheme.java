package vmsim.scheme;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import vmsim.allocator.FrameAllocator;
import vmsim.domain.paging.FrameTable;
import vmsim.domain.paging.PageTable;
import vmsim.domain.paging.PageTableEntry;
import vmsim.domain.paging.ResidentKey;
import vmsim.model.FrameAddress;
import vmsim.model.MemoryLayout;
import vmsim.model.MemoryReference;
import vmsim.model.PagedAddress;
import vmsim.model.ProcessId;
import vmsim.model.ProtectionBits;
import vmsim.model.VirtualAddress;
import vmsim.policy.ReplacementPolicy;
import vmsim.policy.VictimContext;

public final class PagingScheme implements MemoryScheme {

    private static final ProtectionBits READ_WRITE = new ProtectionBits(true, true);

    private final MemoryLayout layout;
    private final ReplacementPolicy policy;
    private final FrameAllocator allocator;
    private final FrameTable frameTable = new FrameTable();
    private final Map<ProcessId, PageTable> pageTables = new HashMap<>();
    private final BackingStore backingStore = new BackingStore();
    private final Statistics statistics = new Statistics();
    private final Set<ResidentKey> everTouched = new HashSet<>();

    public PagingScheme(MemoryLayout layout, ReplacementPolicy policy, FrameAllocator allocator) {
        this.layout = layout;
        this.policy = policy;
        this.allocator = allocator;
    }

    @Override
    public Statistics statistics() {
        return statistics;
    }

    @Override
    public TranslationResult translate(MemoryReference reference) {
        VirtualAddress address = reference.address();
        if (!(address instanceof PagedAddress paged)) {
            return new TranslationResult.InvalidAddress(reference, "expected paged address");
        }
        PageTable table = pageTable(reference.process());
        PageTableEntry entry = table.get(paged.pageNumber());
        if (entry == null || !entry.isValid()) {
            return new TranslationResult.PageFault(new ResidentKey(reference.process(), paged.pageNumber()));
        }
        if (!entry.protection().permits(reference.type())) {
            return new TranslationResult.ProtectionFault(reference);
        }
        FrameAddress physical = new FrameAddress(entry.frame(), paged.offset(), layout.pageSizeBytes());
        return new TranslationResult.Hit(physical, entry.protection());
    }

    @Override
    public StepReport access(MemoryReference reference, int timeIndex) {
        TranslationResult result = translate(reference);
        return switch (result) {
            case TranslationResult.Hit hit -> onHit(reference, timeIndex, hit);
            case TranslationResult.PageFault fault -> onPageFault(reference, timeIndex, fault.page());
            case TranslationResult.ProtectionFault protection -> {
                statistics.protectionFault();
                yield trap(protection);
            }
            case TranslationResult.InvalidAddress invalid -> {
                statistics.invalidAccess();
                yield trap(invalid);
            }
            default -> throw new IllegalStateException("unexpected translation result: " + result);
        };
    }

    @Override
    public MemoryView view() {
        int capacity = allocator.capacity();
        List<MemoryView.FrameSlot> slots = new ArrayList<>(capacity);
        for (int index = 0; index < capacity; index++) {
            ResidentKey occupant = frameTable.occupant(index);
            if (occupant == null) {
                slots.add(new MemoryView.FrameSlot(index, Optional.empty(), false, false));
                continue;
            }
            PageTableEntry entry = pageTable(occupant.process()).get(occupant.pageNumber());
            slots.add(new MemoryView.FrameSlot(index, Optional.of(occupant), entry.isValid(),
                    entry.isReferenced()));
        }
        return new MemoryView(slots, backingStore.swappedOut());
    }

    private StepReport trap(TranslationResult result) {
        return new StepReport(result, OptionalInt.empty(), Optional.empty(), Optional.empty());
    }

    private StepReport onHit(MemoryReference reference, int timeIndex, TranslationResult.Hit hit) {
        PagedAddress paged = (PagedAddress) reference.address();
        ResidentKey key = new ResidentKey(reference.process(), paged.pageNumber());
        PageTableEntry entry = pageTable(reference.process()).get(paged.pageNumber());
        entry.markReferenced();
        policy.onReference(key, entry.frame(), reference.type(), timeIndex);
        statistics.hit();
        return new StepReport(hit, OptionalInt.of(entry.frame()), Optional.empty(), Optional.empty());
    }

    private StepReport onPageFault(MemoryReference reference, int timeIndex, ResidentKey key) {
        PagedAddress paged = (PagedAddress) reference.address();
        boolean cold = !everTouched.contains(key);
        Optional<ResidentKey> victim = Optional.empty();
        int frame;

        OptionalInt freeFrame = allocator.allocate();
        if (freeFrame.isPresent()) {
            frame = freeFrame.getAsInt();
        } else {
            int victimFrame = policy.selectVictim(victimContext(timeIndex));
            ResidentKey victimKey = frameTable.occupant(victimFrame);
            PageTableEntry victimEntry = pageTable(victimKey.process()).get(victimKey.pageNumber());
            backingStore.write(victimKey);
            victimEntry.invalidate();
            frameTable.clear(victimFrame);
            policy.onEvict(victimKey, victimFrame);
            frame = victimFrame;
            victim = Optional.of(victimKey);
        }

        backingStore.read(key);
        PageTableEntry entry = pageTable(reference.process()).getOrCreate(paged.pageNumber(), READ_WRITE);
        entry.mapTo(frame);
        entry.markReferenced();
        frameTable.assign(frame, key);
        policy.onLoad(key, frame, timeIndex);
        everTouched.add(key);
        MissType missType = cold ? MissType.COLD : MissType.CAPACITY;
        statistics.fault(missType);
        return new StepReport(new TranslationResult.PageFault(key), OptionalInt.of(frame), victim,
                Optional.of(missType));
    }

    private PageTable pageTable(ProcessId process) {
        return pageTables.computeIfAbsent(process, ignored -> new PageTable());
    }

    private VictimContext victimContext(int timeIndex) {
        Map<Integer, ResidentKey> occupants = frameTable.snapshot();
        Set<ResidentKey> residents = new LinkedHashSet<>(occupants.values());
        return new VictimContext() {
            @Override
            public int currentTime() {
                return timeIndex;
            }

            @Override
            public Set<ResidentKey> residents() {
                return residents;
            }

            @Override
            public Map<Integer, ResidentKey> frameOccupants() {
                return occupants;
            }

            @Override
            public boolean isReferenced(int frame) {
                ResidentKey key = occupants.get(frame);
                if (key == null) {
                    return false;
                }
                PageTableEntry entry = pageTable(key.process()).get(key.pageNumber());
                return entry != null && entry.isReferenced();
            }

            @Override
            public void clearReferenced(int frame) {
                ResidentKey key = occupants.get(frame);
                if (key == null) {
                    return;
                }
                PageTableEntry entry = pageTable(key.process()).get(key.pageNumber());
                if (entry != null) {
                    entry.clearReferenced();
                }
            }
        };
    }
}
