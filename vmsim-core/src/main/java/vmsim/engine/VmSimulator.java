package vmsim.engine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.OptionalLong;
import vmsim.allocator.BitmapFrameAllocator;
import vmsim.allocator.FrameAllocator;
import vmsim.api.Access;
import vmsim.api.AccessOutcome;
import vmsim.api.AddressField;
import vmsim.api.AddressTranslation;
import vmsim.api.FaultResolution;
import vmsim.api.FrameView;
import vmsim.api.LookupStep;
import vmsim.api.MemorySimulator;
import vmsim.api.MemorySnapshot;
import vmsim.api.PageTableRow;
import vmsim.api.PolicyHint;
import vmsim.api.Protection;
import vmsim.api.ReferenceProgram;
import vmsim.api.SimulationConfig;
import vmsim.api.SimulationListener;
import vmsim.api.SimulationSnapshot;
import vmsim.api.StatsSnapshot;
import vmsim.api.StepEvent;
import vmsim.api.SwapItemView;
import vmsim.api.TableKind;
import vmsim.api.TableSnapshot;
import vmsim.domain.paging.ResidentKey;
import vmsim.model.AccessType;
import vmsim.model.MemoryLayout;
import vmsim.model.MemoryReference;
import vmsim.model.PagedAddress;
import vmsim.model.ProcessId;
import vmsim.policy.FifoPolicy;
import vmsim.policy.LfuPolicy;
import vmsim.policy.LruPolicy;
import vmsim.policy.NruPolicy;
import vmsim.policy.RandomPolicy;
import vmsim.policy.ReplacementPolicy;
import vmsim.scheme.MemoryScheme;
import vmsim.scheme.MemoryView;
import vmsim.scheme.PagingScheme;
import vmsim.scheme.Statistics;
import vmsim.scheme.StepReport;
import vmsim.scheme.TranslationResult;

final class VmSimulator implements MemorySimulator {

    private static final Protection READ_WRITE = new Protection(true, true);

    private final List<SimulationListener> listeners = new ArrayList<>();
    private SimulationConfig config;
    private ReferenceProgram program;
    private MemoryLayout layout;
    private MemoryScheme scheme;
    private int cursor;

    @Override
    public void configure(SimulationConfig config, ReferenceProgram program) {
        this.config = config;
        this.program = program;
        this.layout = new MemoryLayout(config.pageSizeBytes(), config.frameCount());
        this.scheme = buildScheme();
        this.cursor = 0;
        SimulationSnapshot snapshot = snapshot();
        for (SimulationListener listener : listeners) {
            listener.onConfigured(snapshot);
        }
    }

    @Override
    public void reset() {
        this.scheme = buildScheme();
        this.cursor = 0;
        SimulationSnapshot snapshot = snapshot();
        for (SimulationListener listener : listeners) {
            listener.onReset(snapshot);
        }
    }

    @Override
    public boolean hasNext() {
        return program != null && cursor < program.accesses().size();
    }

    @Override
    public void step() {
        if (!hasNext()) {
            return;
        }
        Access access = program.accesses().get(cursor);
        MemoryReference reference = toReference(access);
        StepReport report = scheme.access(reference, cursor);
        StepEvent event = buildPagingStep(access, reference, report);
        cursor++;
        for (SimulationListener listener : listeners) {
            listener.onStep(event);
        }
        if (!hasNext()) {
            StatsSnapshot finalStats = stats();
            for (SimulationListener listener : listeners) {
                listener.onCompleted(finalStats);
            }
        }
    }

    @Override
    public SimulationSnapshot snapshot() {
        MemoryView view = scheme.view();
        return new SimulationSnapshot(config, pagingMemory(view, -1, -1), pagingTables(view, -1, null), stats(), program,
                cursor);
    }

    @Override
    public void addListener(SimulationListener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(SimulationListener listener) {
        listeners.remove(listener);
    }

    private MemoryScheme buildScheme() {
        FrameAllocator allocator = new BitmapFrameAllocator(config.frameCount());
        return new PagingScheme(layout, buildPolicy(), allocator);
    }

    private ReplacementPolicy buildPolicy() {
        return switch (config.policy()) {
            case FIFO -> new FifoPolicy();
            case LRU -> new LruPolicy();
            case NRU -> new NruPolicy(config.frameCount());
            case LFU -> new LfuPolicy();
            case RANDOM -> new RandomPolicy(config.seed());
        };
    }

    private MemoryReference toReference(Access access) {
        AccessType type = switch (access.type()) {
            case READ -> AccessType.READ;
            case WRITE -> AccessType.WRITE;
        };
        PagedAddress address = layout.decompose(access.virtualAddress());
        return new MemoryReference(new ProcessId(access.processId()), address, type);
    }

    private StepEvent buildPagingStep(Access access, MemoryReference reference, StepReport report) {
        PagedAddress address = (PagedAddress) reference.address();
        AccessOutcome outcome = outcome(report.result());
        MemoryView view = scheme.view();
        AddressTranslation translation = pagingTranslation(access.virtualAddress(), address.pageNumber(),
                address.offset(), report.frame());
        FaultResolution resolution = resolution(report);
        int loadedFrame = report.frame().orElse(-1);
        int victimFrame = report.victim().isPresent() ? loadedFrame : -1;
        MemorySnapshot memory = pagingMemory(view, loadedFrame, victimFrame);
        TableSnapshot tables = pagingTables(view, address.pageNumber(),
                report.victim().map(ResidentKey::pageNumber).orElse(null));
        return new StepEvent(access, translation, outcome, resolution, memory, tables, stats());
    }

    private AccessOutcome outcome(TranslationResult result) {
        return switch (result) {
            case TranslationResult.Hit ignored -> AccessOutcome.HIT;
            case TranslationResult.PageFault ignored -> AccessOutcome.PAGE_FAULT;
            case TranslationResult.ProtectionFault ignored -> AccessOutcome.PROTECTION_FAULT;
            case TranslationResult.InvalidAddress ignored -> AccessOutcome.PAGE_FAULT;
            default -> throw new IllegalStateException("Unexpected translation result: " + result);
        };
    }

    private AddressTranslation pagingTranslation(long virtualAddress, int page, int offset, OptionalInt frame) {
        int shift = Integer.numberOfTrailingZeros(config.pageSizeBytes());
        List<AddressField> fields = List.of(
                new AddressField("Página", 31, shift, page, 0),
                new AddressField("Deslocamento", Math.max(shift - 1, 0), 0, offset, 1));
        if (frame.isPresent()) {
            int resolved = frame.getAsInt();
            long physical = (long) resolved * config.pageSizeBytes() + offset;
            List<LookupStep> path = List.of(new LookupStep(TableKind.PAGE_TABLE, page, page, resolved,
                    "página " + page + " → frame " + resolved));
            return new AddressTranslation(virtualAddress, fields, path,
                    OptionalLong.of(physical), OptionalInt.of(resolved));
        }
        List<LookupStep> path = List.of(new LookupStep(TableKind.PAGE_TABLE, page, page, -1,
                "página " + page + " não residente"));
        return new AddressTranslation(virtualAddress, fields, path, OptionalLong.empty(),
                OptionalInt.empty());
    }

    private FaultResolution resolution(StepReport report) {
        if (!(report.result() instanceof TranslationResult.PageFault)) {
            return null;
        }
        int target = report.frame().orElse(-1);
        boolean hasVictim = report.victim().isPresent();
        Integer victimFrame = hasVictim ? target : null;
        Map<Integer, String> reasons = hasVictim
                ? Map.of(target, "página " + report.victim().get().pageNumber() + " — " + policyReason())
                : Map.of();
        PolicyHint hint = new PolicyHint(config.policy(), hasVictim ? target : -1, reasons, null);
        return new FaultResolution(target, victimFrame, hint);
    }

    private String policyReason() {
        return switch (config.policy()) {
            case FIFO -> "mais antiga (FIFO)";
            case LRU -> "usada há mais tempo (LRU)";
            case NRU -> "bit de referência 0 (NRU)";
            case LFU -> "menos frequente (LFU)";
            case RANDOM -> "escolha aleatória";
        };
    }

    private MemorySnapshot pagingMemory(MemoryView view, int loadedFrame, int victimFrame) {
        List<FrameView> frames = new ArrayList<>(view.frames().size());
        for (MemoryView.FrameSlot slot : view.frames()) {
            if (slot.occupant().isEmpty()) {
                frames.add(new FrameView(slot.index(), true, -1, -1, "", false, false, false, false, false,
                        0, 0, 0));
                continue;
            }
            ResidentKey key = slot.occupant().get();
            boolean justLoaded = slot.index() == loadedFrame;
            boolean victim = slot.index() == victimFrame;
            frames.add(new FrameView(slot.index(), false, key.process().value(), key.pageNumber(),
                    label(key), slot.valid(), slot.referenced(), victim, justLoaded, false, 0, 0, 0));
        }
        List<SwapItemView> swap = new ArrayList<>(view.swap().size());
        for (ResidentKey key : view.swap()) {
            swap.add(new SwapItemView(key.process().value(), key.pageNumber(), label(key)));
        }
        return new MemorySnapshot(frames, swap);
    }

    private TableSnapshot pagingTables(MemoryView view, int highlightPage, Integer victimPage) {
        List<PageTableRow> rows = new ArrayList<>();
        for (MemoryView.FrameSlot slot : view.frames()) {
            if (slot.occupant().isPresent()) {
                ResidentKey key = slot.occupant().get();
                rows.add(new PageTableRow(key.pageNumber(), true, slot.index(), slot.referenced(),
                        READ_WRITE, 0, 0));
            }
        }
        for (ResidentKey key : view.swap()) {
            rows.add(new PageTableRow(key.pageNumber(), false, -1, false, READ_WRITE, 0, 0));
        }
        rows.sort(Comparator.comparingInt(PageTableRow::pageNumber));
        Map<Integer, List<PageTableRow>> pageTables = new HashMap<>();
        pageTables.put(processId(), rows);
        Integer highlight = highlightPage >= 0 ? highlightPage : null;
        return new TableSnapshot(pageTables, highlight, victimPage);
    }

    private StatsSnapshot stats() {
        Statistics statistics = scheme.statistics();
        return new StatsSnapshot(statistics.accesses(), statistics.hits(), statistics.faults(),
                statistics.coldMisses(), statistics.capacityMisses(), statistics.blockedAccesses());
    }

    private int processId() {
        if (program == null || program.accesses().isEmpty()) {
            return 1;
        }
        return program.accesses().get(0).processId();
    }

    private String label(ResidentKey key) {
        return "P" + key.process().value() + ":p" + key.pageNumber();
    }
}
