package vmsim.domain.paging;

import java.util.HashMap;
import java.util.Map;

public final class FrameTable {

    private final Map<Integer, ResidentKey> occupants = new HashMap<>();

    public void assign(int frame, ResidentKey key) {
        occupants.put(frame, key);
    }

    public void clear(int frame) {
        occupants.remove(frame);
    }

    public ResidentKey occupant(int frame) {
        return occupants.get(frame);
    }

    public Map<Integer, ResidentKey> snapshot() {
        return new HashMap<>(occupants);
    }
}
