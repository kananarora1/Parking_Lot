package com.parkinglot;

public enum SlotType {
    SMALL(1), MEDIUM(2), LARGE(3);

    final int size;
    SlotType(int size) { this.size = size; }
}
