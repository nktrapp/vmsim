package vmsim.workload;

import java.util.ArrayList;
import java.util.List;
import vmsim.api.Access;
import vmsim.api.AccessType;
import vmsim.api.ReferenceProgram;
import vmsim.api.ReplacementPolicy;
import vmsim.api.SimulationConfig;

public final class ReferenceStringParser {

    private static final int PAGE_SIZE = 4096;
    private static final int PROCESS = 1;

    private ReferenceStringParser() {
    }

    public static ReferenceProgram parse(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("sequência vazia");
        }
        String[] tokens = input.trim().split("[\\s,]+");
        List<Access> accesses = new ArrayList<>();
        for (String token : tokens) {
            if (token.isEmpty()) {
                continue;
            }
            int page = parsePage(token);
            accesses.add(new Access(PROCESS, (long) page * PAGE_SIZE, AccessType.READ, accesses.size()));
        }
        if (accesses.isEmpty()) {
            throw new IllegalArgumentException("sequência vazia");
        }
        SimulationConfig config = new SimulationConfig(ReplacementPolicy.FIFO, 3, PAGE_SIZE, 1L);
        return new ReferenceProgram("Manual", "Sequência de páginas digitada pelo usuário.",
                config, accesses, "Reference string manual (paginação).");
    }

    private static int parsePage(String token) {
        int page;
        try {
            page = Integer.parseInt(token);
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("valor inválido: " + token);
        }
        if (page < 0) {
            throw new IllegalArgumentException("página negativa: " + token);
        }
        return page;
    }
}
