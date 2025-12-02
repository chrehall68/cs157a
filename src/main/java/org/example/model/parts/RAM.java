package org.example.model.parts;

public record RAM(
        PartId partId,
        int clockSpeedMhz,
        int ramGb,
        int numSticks) {
}