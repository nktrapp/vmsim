package vmsim.policy;

import java.util.Iterator;
import java.util.LinkedHashSet;
import vmsim.domain.paging.ResidentKey;
import vmsim.model.AccessType;

public final class LruPolicy implements ReplacementPolicy {

    private final LinkedHashSet<Integer> recency = new LinkedHashSet<>();

    @Override
    public void onLoad(ResidentKey key, int frame, int timeIndex) {
        touch(frame);
    }

    @Override
    public void onReference(ResidentKey key, int frame, AccessType type, int timeIndex) {
        touch(frame);
    }

    @Override
    public int selectVictim(VictimContext context) {
        Iterator<Integer> iterator = recency.iterator();
        if (!iterator.hasNext()) {
            throw new IllegalStateException("no resident frame to evict");
        }
        return iterator.next();
    }

    @Override
    public void onEvict(ResidentKey key, int frame) {
        recency.remove(frame);
    }

    @Override
    public void reset() {
        recency.clear();
    }

    @Override
    public String name() {
        return "LRU";
    }

    private void touch(int frame) {
        recency.remove(frame);
        recency.add(frame);
    }
}
