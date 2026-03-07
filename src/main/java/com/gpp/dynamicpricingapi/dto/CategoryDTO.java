package com.gpp.dynamicpricingapi.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record CategoryDTO(
        UUID id,
        @NotBlank(message = "Category name cannot be blank") String name,
        UUID parentId
) {}
