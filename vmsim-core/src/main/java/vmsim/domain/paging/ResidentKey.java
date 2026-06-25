package vmsim.domain.paging;

import vmsim.model.ProcessId;

public record ResidentKey(ProcessId process, int pageNumber) {}
