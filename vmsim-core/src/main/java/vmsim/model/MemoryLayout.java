package vmsim.model;

public record MemoryLayout(int pageSizeBytes, int frameCount) {

    public MemoryLayout {
        if (pageSizeBytes <= 0 || (pageSizeBytes & (pageSizeBytes - 1)) != 0) {
            throw new IllegalArgumentException("pageSizeBytes must be a positive power of two: " + pageSizeBytes);
        }
        if (frameCount <= 0) {
            throw new IllegalArgumentException("frameCount must be positive: " + frameCount);
        }
    }

    public int pageShift() {
        return Integer.numberOfTrailingZeros(pageSizeBytes);
    }

    public int offsetMask() {
        return pageSizeBytes - 1;
    }

    public PagedAddress decompose(long virtualAddress) {
        int pageNumber = (int) (virtualAddress >>> pageShift());
        int offset = (int) (virtualAddress & offsetMask());
        return new PagedAddress(pageNumber, offset);
    }
}
