package vmsim.policy;

import java.util.Map;
import java.util.Set;
import vmsim.domain.paging.ResidentKey;

public interface VictimContext {

    int currentTime();

    Set<ResidentKey> residents();

    Map<Integer, ResidentKey> frameOccupants();

    boolean isReferenced(int frame);

    void clearReferenced(int frame);
}
