package vmsim.policy;

import java.util.ArrayDeque;
import java.util.Deque;
import vmsim.domain.paging.ResidentKey;
import vmsim.model.AccessType;

public final class FifoPolicy implements ReplacementPolicy {

    private final Deque<Integer> loadOrder = new ArrayDeque<>();

    @Override
    public void onLoad(ResidentKey key, int frame, int timeIndex) {
        loadOrder.addLast(frame);
    }

    @Override
    public void onReference(ResidentKey key, int frame, AccessType type, int timeIndex) {
    }

    @Override
    public int selectVictim(VictimContext context) {
        Integer oldest = loadOrder.peekFirst();
        if (oldest == null) {
            throw new IllegalStateException("no resident frame to evict");
        }
        return oldest;
    }

    @Override
    public void onEvict(ResidentKey key, int frame) {
        loadOrder.remove(frame);
    }

    @Override
    public void reset() {
        loadOrder.clear();
    }

    @Override
    public String name() {
        return "FIFO";
    }
}
