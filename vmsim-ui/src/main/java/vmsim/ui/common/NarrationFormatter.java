package vmsim.ui.common;

import vmsim.api.FaultResolution;
import vmsim.api.StepEvent;

public final class NarrationFormatter {

    private NarrationFormatter() {
    }

    public static String format(StepEvent event) {
        String prefix = "Acesso #" + (event.access().stepIndex() + 1)
                + ": vaddr 0x" + Long.toHexString(event.access().virtualAddress());
        return switch (event.outcome()) {
            case HIT -> prefix + " — ACERTO no frame " + event.translation().resolvedFrame().orElse(-1);
            case PAGE_FAULT -> prefix + " — FALTA; " + faultDetail(event);
            case PROTECTION_FAULT -> prefix + " — FALTA DE PROTEÇÃO";
        };
    }

    private static String faultDetail(StepEvent event) {
        FaultResolution resolution = event.resolution();
        if (resolution == null) {
            return "página carregada";
        }
        StringBuilder detail = new StringBuilder("carregada no frame ").append(resolution.targetFrame());
        if (resolution.victimFrame() != null) {
            String reason = resolution.policyHint().perFrameMetric().get(resolution.victimFrame());
            detail.append(" substituindo ").append(reason != null ? reason : "uma página");
        }
        return detail.toString();
    }
}
