package org.example.model;

import java.math.BigDecimal;

public record Sell(
        int vendorId,
        String manufacturer,
        String manufacturerPartId,
        int inventory,
        String productLink,
        BigDecimal price) {
}
