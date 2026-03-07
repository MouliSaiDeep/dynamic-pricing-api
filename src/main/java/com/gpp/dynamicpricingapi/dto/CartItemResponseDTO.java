package com.gpp.dynamicpricingapi.dto;

import com.gpp.dynamicpricingapi.entity.enums.CartItemStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CartItemResponseDTO(
        UUID id,
        VariantDTO variant,
        Integer quantity,
        BigDecimal snapshottedPrice,
        CartItemStatus status,
        OffsetDateTime expiresAt
) {}
