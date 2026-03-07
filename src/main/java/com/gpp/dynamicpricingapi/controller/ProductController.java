package com.gpp.dynamicpricingapi.controller;

import com.gpp.dynamicpricingapi.dto.ProductRequestDTO;
import com.gpp.dynamicpricingapi.dto.ProductResponseDTO;
import com.gpp.dynamicpricingapi.dto.PriceCalculationResponseDTO;
import com.gpp.dynamicpricingapi.service.PricingService;
import com.gpp.dynamicpricingapi.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final PricingService pricingService;

    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(@Valid @RequestBody ProductRequestDTO requestDTO) {
        ProductResponseDTO response = productService.createProduct(requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable UUID id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/{variantId}/price")
    public ResponseEntity<PriceCalculationResponseDTO> calculatePrice(
            @PathVariable UUID variantId,
            @RequestParam(defaultValue = "1") int quantity,
            @RequestParam(required = false) String userTier,
            @RequestParam(required = false) String promoCode) {
        
        PriceCalculationResponseDTO response = pricingService.calculatePrice(variantId, quantity, userTier, promoCode);
        return ResponseEntity.ok(response);
    }
}
