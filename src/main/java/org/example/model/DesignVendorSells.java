package org.example.model;

import java.math.BigDecimal;

public record DesignVendorSells(
        String manufacturer,
        String manufacturerPartId,
        String vendor,
        String websiteLink,
        int inventory,
        String productLink,
        BigDecimal price) {
}
