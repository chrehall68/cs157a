package org.example.model.parts;

public record Motherboard(
        PartId partId,
        int pcieSlots,
        int ramSlots,
        int cpuSlots,
        int maxMemoryGb) {
}