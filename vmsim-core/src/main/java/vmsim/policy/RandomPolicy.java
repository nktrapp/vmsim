package vmsim.policy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import vmsim.domain.paging.ResidentKey;
import vmsim.model.AccessType;

public final class RandomPolicy implements ReplacementPolicy {

    private final long seed;
    private Random random;

    public RandomPolicy(long seed) {
        this.seed = seed;
        this.random = new Random(seed);
    }

    @Override
    public void onLoad(ResidentKey key, int frame, int timeIndex) {
    }

    @Override
    public void onReference(ResidentKey key, int frame, AccessType type, int timeIndex) {
    }

    @Override
    public int selectVictim(VictimContext context) {
        List<Integer> frames = new ArrayList<>(context.frameOccupants().keySet());
        frames.sort(Integer::compareTo);
        return frames.get(random.nextInt(frames.size()));
    }

    @Override
    public void onEvict(ResidentKey key, int frame) {
    }

    @Override
    public void reset() {
        this.random = new Random(seed);
    }

    @Override
    public String name() {
        return "Random";
    }
}
