package vmsim.api;

import java.util.List;

public record NruSweepView(int handStart, int handEnd, List<NruVisit> visits) {
}
