package com.gpp.dynamicpricingapi.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CartResponseDTO(
        UUID id,
        UUID userId,
        List<CartItemResponseDTO> items,
        BigDecimal totalPrice
) {}
