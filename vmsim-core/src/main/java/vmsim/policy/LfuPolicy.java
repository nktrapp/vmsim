package vmsim.policy;

import java.util.HashMap;
import java.util.Map;
import vmsim.domain.paging.ResidentKey;
import vmsim.model.AccessType;

public final class LfuPolicy implements ReplacementPolicy {

    private final Map<Integer, Integer> frequency = new HashMap<>();
    private final Map<Integer, Integer> loadOrder = new HashMap<>();
    private int sequence;

    @Override
    public void onLoad(ResidentKey key, int frame, int timeIndex) {
        frequency.put(frame, 1);
        loadOrder.put(frame, sequence++);
    }

    @Override
    public void onReference(ResidentKey key, int frame, AccessType type, int timeIndex) {
        frequency.merge(frame, 1, Integer::sum);
    }

    @Override
    public int selectVictim(VictimContext context) {
        int victim = -1;
        int bestFrequency = Integer.MAX_VALUE;
        int bestOrder = Integer.MAX_VALUE;
        for (int frame : context.frameOccupants().keySet()) {
            int freq = frequency.getOrDefault(frame, 0);
            int order = loadOrder.getOrDefault(frame, 0);
            if (freq < bestFrequency || (freq == bestFrequency && order < bestOrder)) {
                bestFrequency = freq;
                bestOrder = order;
                victim = frame;
            }
        }
        if (victim < 0) {
            throw new IllegalStateException("no resident frame to evict");
        }
        return victim;
    }

    @Override
    public void onEvict(ResidentKey key, int frame) {
        frequency.remove(frame);
        loadOrder.remove(frame);
    }

    @Override
    public void reset() {
        frequency.clear();
        loadOrder.clear();
        sequence = 0;
    }

    @Override
    public String name() {
        return "LFU";
    }
}
