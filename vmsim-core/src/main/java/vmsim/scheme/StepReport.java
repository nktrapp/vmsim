package vmsim.scheme;

import java.util.Optional;
import java.util.OptionalInt;
import vmsim.domain.paging.ResidentKey;

public record StepReport(TranslationResult result, OptionalInt frame, Optional<ResidentKey> victim,
                         Optional<MissType> missType) {}
