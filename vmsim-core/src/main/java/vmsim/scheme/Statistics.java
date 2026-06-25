package vmsim.scheme;

public final class Statistics {

    private int accesses;
    private int hits;
    private int faults;
    private int coldMisses;
    private int capacityMisses;
    private int blockedAccesses;

    public void hit() {
        accesses++;
        hits++;
    }

    public void fault(MissType type) {
        accesses++;
        faults++;
        if (type == MissType.COLD) {
            coldMisses++;
        } else {
            capacityMisses++;
        }
    }

    public void protectionFault() {
        accesses++;
        blockedAccesses++;
    }

    public void invalidAccess() {
        accesses++;
        blockedAccesses++;
    }

    public int accesses() {
        return accesses;
    }

    public int hits() {
        return hits;
    }

    public int faults() {
        return faults;
    }

    public int coldMisses() {
        return coldMisses;
    }

    public int capacityMisses() {
        return capacityMisses;
    }

    public int blockedAccesses() {
        return blockedAccesses;
    }
}
