package com.gpp.dynamicpricingapi.service;

import com.gpp.dynamicpricingapi.dto.CartItemRequestDTO;
import com.gpp.dynamicpricingapi.dto.CartItemResponseDTO;
import com.gpp.dynamicpricingapi.dto.CartResponseDTO;
import com.gpp.dynamicpricingapi.dto.PriceCalculationResponseDTO;
import com.gpp.dynamicpricingapi.dto.VariantDTO;
import com.gpp.dynamicpricingapi.entity.Cart;
import com.gpp.dynamicpricingapi.entity.CartItem;
import com.gpp.dynamicpricingapi.entity.Variant;
import com.gpp.dynamicpricingapi.entity.enums.CartItemStatus;
import com.gpp.dynamicpricingapi.exception.BadRequestException;
import com.gpp.dynamicpricingapi.exception.ResourceNotFoundException;
import com.gpp.dynamicpricingapi.repository.CartItemRepository;
import com.gpp.dynamicpricingapi.repository.CartRepository;
import com.gpp.dynamicpricingapi.repository.VariantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final VariantRepository variantRepository;
    private final InventoryService inventoryService;
    private final PricingService pricingService;

    @Transactional
    public CartResponseDTO addItemToCart(UUID userId, CartItemRequestDTO requestDTO) {
        Cart cart = cartRepository.findAll().stream()
                .filter(c -> c.getUserId().equals(userId))
                .findFirst()
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserId(userId);
                    return cartRepository.save(newCart);
                });

        Variant variant = variantRepository.findById(requestDTO.variantId())
                .orElseThrow(() -> new ResourceNotFoundException("Variant not found with ID: " + requestDTO.variantId()));

        // Reserve inventory first (throws exception if overselling happens)
        inventoryService.reserveInventory(variant.getId(), requestDTO.quantity());

        // Snapshot price after reserve
        PriceCalculationResponseDTO priceCalc = pricingService.calculatePrice(variant.getId(), requestDTO.quantity(), null, null);
        BigDecimal snapshottedPrice = priceCalc.finalPrice();

        CartItem item = new CartItem();
        item.setCart(cart);
        item.setVariant(variant);
        item.setQuantity(requestDTO.quantity());
        item.setSnapshottedPrice(snapshottedPrice);
        item.setStatus(CartItemStatus.RESERVED);
        item.setExpiresAt(OffsetDateTime.now().plusMinutes(15));

        cartItemRepository.save(item);
        cart.getItems().add(item);

        return getCart(userId);
    }

    @Transactional
    public CartResponseDTO validateAndCheckout(UUID userId) {
        Cart cart = cartRepository.findAll().stream()
                .filter(c -> c.getUserId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user"));

        List<CartItem> activeItems = cart.getItems().stream()
                .filter(i -> i.getStatus() == CartItemStatus.RESERVED && i.getExpiresAt().isAfter(OffsetDateTime.now()))
                .toList();

        if (activeItems.isEmpty()) {
            throw new BadRequestException("No active/reserved items in cart to checkout.");
        }

        for (CartItem item : activeItems) {
            inventoryService.deductInventory(item.getVariant().getId(), item.getQuantity());
            item.setStatus(CartItemStatus.PURCHASED);
            cartItemRepository.save(item);
        }

        return getCart(userId);
    }
    
    @Transactional(readOnly = true)
    public CartResponseDTO getCart(UUID userId) {
        Cart cart = cartRepository.findAll().stream()
                 .filter(c -> c.getUserId().equals(userId))
                 .findFirst()
                 .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
                 
        List<CartItemResponseDTO> items = cart.getItems().stream()
            .map(item -> new CartItemResponseDTO(
                    item.getId(),
                    new VariantDTO(item.getVariant().getId(), item.getVariant().getSku(), null, null, null, null),
                    item.getQuantity(),
                    item.getSnapshottedPrice(),
                    item.getStatus(),
                    item.getExpiresAt()
            )).collect(Collectors.toList());
            
        BigDecimal totalPrice = items.stream()
            .filter(i -> i.status() == CartItemStatus.RESERVED || i.status() == CartItemStatus.PURCHASED)
            .map(CartItemResponseDTO::snapshottedPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponseDTO(cart.getId(), cart.getUserId(), items, totalPrice);
    }
}
