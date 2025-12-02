package org.example.model.parts;

public record CPU(
        PartId partId,
        int clockSpeedGhz,
        int powerDrawW,
        int cores) {
}