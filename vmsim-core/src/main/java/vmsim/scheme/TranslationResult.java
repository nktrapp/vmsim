package vmsim.scheme;

import vmsim.domain.paging.ResidentKey;
import vmsim.model.MemoryReference;
import vmsim.model.PhysicalAddress;
import vmsim.model.ProtectionBits;

public interface TranslationResult {

    record Hit(PhysicalAddress physical, ProtectionBits protection) implements TranslationResult {}

    record PageFault(ResidentKey page) implements TranslationResult {}

    record ProtectionFault(MemoryReference reference) implements TranslationResult {}

    record InvalidAddress(MemoryReference reference, String reason) implements TranslationResult {}
}
