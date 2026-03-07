package com.gpp.dynamicpricingapi.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record VariantDTO(
        UUID id,
        String sku,
        Integer stockQuantity,
        Integer reservedQuantity,
        Integer availableQuantity,
        BigDecimal priceAdjustment
) {}
