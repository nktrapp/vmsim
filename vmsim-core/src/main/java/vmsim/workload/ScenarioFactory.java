package vmsim.workload;

import java.util.ArrayList;
import java.util.List;
import vmsim.api.Access;
import vmsim.api.AccessType;
import vmsim.api.ReferenceProgram;
import vmsim.api.ReplacementPolicy;
import vmsim.api.SimulationConfig;

public final class ScenarioFactory {

    private static final int PAGE_SIZE = 4096;
    private static final int PROCESS = 1;

    private ScenarioFactory() {
    }

    public static List<ReferenceProgram> all() {
        return List.of(belady(), thrashing(), locality());
    }

    public static ReferenceProgram belady() {
        int[] pages = {1, 2, 3, 4, 1, 2, 5, 1, 2, 3, 4, 5};
        SimulationConfig config = new SimulationConfig(ReplacementPolicy.FIFO, 3, PAGE_SIZE, 1L);
        return new ReferenceProgram("Anomalia de Belady",
                "FIFO sobre a string clássica. Rode com 3 frames (9 faltas) e depois 4 frames (10 faltas).",
                config, reads(pages),
                "Com FIFO, aumentar os frames pode aumentar as faltas — a anomalia de Belady.");
    }

    public static ReferenceProgram thrashing() {
        int[] pages = {0, 1, 2, 3, 4, 0, 1, 2, 3, 4, 0, 1, 2, 3, 4, 0, 1, 2, 3, 4};
        SimulationConfig config = new SimulationConfig(ReplacementPolicy.LRU, 3, PAGE_SIZE, 1L);
        return new ReferenceProgram("Thrashing",
                "Working set de 5 páginas em 3 frames. Quase todo acesso falta; aumente para 5 frames e veja colapsar.",
                config, reads(pages),
                "Quando o working set não cabe, a taxa de faltas dispara (thrashing).");
    }

    public static ReferenceProgram locality() {
        int[] pages = {0, 1, 0, 1, 0, 1, 10, 11, 10, 11, 10, 11};
        SimulationConfig config = new SimulationConfig(ReplacementPolicy.LRU, 3, PAGE_SIZE, 1L);
        return new ReferenceProgram("Localidade",
                "Dois working sets pequenos, em fases. Poucas faltas; o conjunto residente desliza entre as fases.",
                config, reads(pages),
                "Boa localidade mantém o working set residente e as faltas baixas.");
    }

    private static List<Access> reads(int[] pages) {
        List<Access> accesses = new ArrayList<>(pages.length);
        for (int index = 0; index < pages.length; index++) {
            accesses.add(new Access(PROCESS, (long) pages[index] * PAGE_SIZE, AccessType.READ, index));
        }
        return accesses;
    }
}
