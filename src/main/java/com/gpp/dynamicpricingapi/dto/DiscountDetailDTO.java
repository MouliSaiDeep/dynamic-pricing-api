package com.gpp.dynamicpricingapi.dto;

import java.math.BigDecimal;

public record DiscountDetailDTO(
        String ruleName,
        BigDecimal discountAmount,
        String discountGiven
) {}
