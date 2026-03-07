package com.gpp.dynamicpricingapi.dto;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record PricingRuleDTO(
        UUID id,
        String name,
        String ruleType,
        Integer priority,
        BigDecimal discountAmount,
        String discountType,
        Map<String, Object> conditions,
        Boolean active
) {}
