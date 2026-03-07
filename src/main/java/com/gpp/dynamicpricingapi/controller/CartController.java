package com.gpp.dynamicpricingapi.controller;

import com.gpp.dynamicpricingapi.dto.CartItemRequestDTO;
import com.gpp.dynamicpricingapi.dto.CartResponseDTO;
import com.gpp.dynamicpricingapi.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/{userId}/items")
    public ResponseEntity<CartResponseDTO> addItemToCart(
            @PathVariable UUID userId,
            @Valid @RequestBody CartItemRequestDTO requestDTO) {
        
        CartResponseDTO response = cartService.addItemToCart(userId, requestDTO);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{userId}/checkout")
    public ResponseEntity<CartResponseDTO> checkout(@PathVariable UUID userId) {
        CartResponseDTO response = cartService.validateAndCheckout(userId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{userId}")
    public ResponseEntity<CartResponseDTO> getCart(@PathVariable UUID userId) {
        return ResponseEntity.ok(cartService.getCart(userId));
    }
}
