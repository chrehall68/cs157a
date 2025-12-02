package org.example.model.parts;

public record Cooler(
        PartId partId,
        int tdpDissipatedW,
        int powerDrawW,
        String type) {
}
