package vmsim.domain.paging;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import vmsim.model.ProtectionBits;

public final class PageTable {

    private final Map<Integer, PageTableEntry> entries = new HashMap<>();

    public PageTableEntry get(int page) {
        return entries.get(page);
    }

    public PageTableEntry getOrCreate(int page, ProtectionBits protection) {
        return entries.computeIfAbsent(page, ignored -> new PageTableEntry(protection));
    }

    public Set<Integer> pages() {
        return entries.keySet();
    }

    public Collection<PageTableEntry> entries() {
        return entries.values();
    }
}
