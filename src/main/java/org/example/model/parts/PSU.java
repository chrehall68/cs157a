package org.example.model.parts;

public record PSU(
        PartId partId,
        int wattageWRating,
        String rating,
        int efficiencyLevel) {
}
