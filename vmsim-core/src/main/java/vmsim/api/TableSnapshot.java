package vmsim.api;

import java.util.List;
import java.util.Map;

public record TableSnapshot(
        Map<Integer, List<PageTableRow>> pageTables,
        Integer highlightPage,
        Integer victimRow) {
}
