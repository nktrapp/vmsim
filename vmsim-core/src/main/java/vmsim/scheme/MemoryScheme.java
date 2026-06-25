package vmsim.scheme;

import vmsim.model.MemoryReference;

public interface MemoryScheme {

    TranslationResult translate(MemoryReference reference);

    StepReport access(MemoryReference reference, int timeIndex);

    MemoryView view();

    Statistics statistics();
}
