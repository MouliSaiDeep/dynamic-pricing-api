package com.gpp.dynamicpricingapi.dto;

import java.math.BigDecimal;
import java.util.List;

public record PriceCalculationResponseDTO(
        BigDecimal finalPrice,
        BigDecimal originalPrice,
        List<DiscountDetailDTO> appliedDiscounts
) {}
