package vmsim.policy;

import vmsim.domain.paging.ResidentKey;
import vmsim.model.AccessType;

public interface ReplacementPolicy {

    void onLoad(ResidentKey key, int frame, int timeIndex);

    void onReference(ResidentKey key, int frame, AccessType type, int timeIndex);

    int selectVictim(VictimContext context);

    void onEvict(ResidentKey key, int frame);

    void reset();

    String name();
}
