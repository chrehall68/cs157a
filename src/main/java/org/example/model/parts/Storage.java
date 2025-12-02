package org.example.model.parts;

public record Storage(
        PartId partId,
        int sizeGb,
        String type,
        int sequentialReadSpeedMbs,
        int sequentialWriteSpeedMbs) {
}
