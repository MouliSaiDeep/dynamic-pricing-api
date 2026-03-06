package com.gpp.dynamicpricingapi.repository;

import com.gpp.dynamicpricingapi.entity.CartItem;
import com.gpp.dynamicpricingapi.entity.enums.CartItemStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, UUID> {

    // Find expired reservations
    List<CartItem> findByStatusAndExpiresAtBefore(CartItemStatus status, OffsetDateTime time);

    // Find active cart item for a variant in a cart
    @Query("SELECT ci FROM CartItem ci WHERE ci.cart.id = :cartId AND ci.variant.id = :variantId AND ci.status = 'RESERVED'")
    List<CartItem> findActiveByCartAndVariant(@Param("cartId") UUID cartId, @Param("variantId") UUID variantId);
}
