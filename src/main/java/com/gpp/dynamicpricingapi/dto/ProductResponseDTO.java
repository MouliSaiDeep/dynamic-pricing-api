package com.gpp.dynamicpricingapi.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ProductResponseDTO(
        UUID id,
        String name,
        String description,
        BigDecimal basePrice,
        String status,
        CategoryDTO category,
        List<VariantDTO> variants
) {}
