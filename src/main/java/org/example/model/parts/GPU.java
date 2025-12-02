package org.example.model.parts;

public record GPU(
        PartId partId,
        int clockSpeedGhz,
        int vramGb,
        int powerDrawW,
        int tflops) {
}