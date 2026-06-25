package vmsim.model;

public record PagedAddress(int pageNumber, int offset) implements VirtualAddress {
}
