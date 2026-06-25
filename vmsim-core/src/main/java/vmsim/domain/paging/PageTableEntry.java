package vmsim.domain.paging;

import vmsim.model.ProtectionBits;

public final class PageTableEntry {

    private final ProtectionBits protection;
    private boolean valid;
    private int frame;
    private boolean referenced;

    public PageTableEntry(ProtectionBits protection) {
        this.protection = protection;
        this.frame = -1;
    }

    public boolean isValid() {
        return valid;
    }

    public int frame() {
        return frame;
    }

    public boolean isReferenced() {
        return referenced;
    }

    public ProtectionBits protection() {
        return protection;
    }

    public void mapTo(int frame) {
        this.frame = frame;
        this.valid = true;
    }

    public void invalidate() {
        this.valid = false;
        this.frame = -1;
        this.referenced = false;
    }

    public void markReferenced() {
        this.referenced = true;
    }

    public void clearReferenced() {
        this.referenced = false;
    }
}
