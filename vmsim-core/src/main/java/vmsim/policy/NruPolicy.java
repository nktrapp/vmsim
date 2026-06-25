package vmsim.policy;

import vmsim.domain.paging.ResidentKey;
import vmsim.model.AccessType;

public final class NruPolicy implements ReplacementPolicy {

    private final int capacity;
    private int hand;

    public NruPolicy(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
    }

    @Override
    public void onLoad(ResidentKey key, int frame, int timeIndex) {
    }

    @Override
    public void onReference(ResidentKey key, int frame, AccessType type, int timeIndex) {
    }

    @Override
    public int selectVictim(VictimContext context) {
        while (context.isReferenced(hand)) {
            context.clearReferenced(hand);
            hand = (hand + 1) % capacity;
        }
        int victim = hand;
        hand = (hand + 1) % capacity;
        return victim;
    }

    @Override
    public void onEvict(ResidentKey key, int frame) {
    }

    @Override
    public void reset() {
        hand = 0;
    }

    @Override
    public String name() {
        return "NRU";
    }
}
