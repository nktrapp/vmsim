package vmsim.scheme;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import vmsim.domain.paging.ResidentKey;

public final class BackingStore {

    private final Set<ResidentKey> swappedOut = new LinkedHashSet<>();

    public void write(ResidentKey key) {
        swappedOut.add(key);
    }

    public void read(ResidentKey key) {
        swappedOut.remove(key);
    }

    public List<ResidentKey> swappedOut() {
        return List.copyOf(swappedOut);
    }
}
