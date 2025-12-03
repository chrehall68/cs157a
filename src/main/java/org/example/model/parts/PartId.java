package org.example.model.parts;

public record PartId(String manufacturer, String partId) {
    @Override
    public final String toString() {
        return manufacturer + " " + partId;
    }
}
