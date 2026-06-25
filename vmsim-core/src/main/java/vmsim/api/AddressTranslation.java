package vmsim.api;

import java.util.List;
import java.util.OptionalInt;
import java.util.OptionalLong;

public record AddressTranslation(
        long virtualAddress,
        List<AddressField> fields,
        List<LookupStep> lookupPath,
        OptionalLong physicalAddress,
        OptionalInt resolvedFrame) {
}
