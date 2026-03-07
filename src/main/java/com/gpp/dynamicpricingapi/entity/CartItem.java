package com.gpp.dynamicpricingapi.entity;

import com.gpp.dynamicpricingapi.entity.enums.CartItemStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "cart_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false)
    private Variant variant;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "snapshotted_price", nullable = false)
    private BigDecimal snapshottedPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CartItemStatus status;

    @Column(name = "expires_at")
    private OffsetDateTime expiresAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    public CartItemStatus getStatus() { return this.status; }
    public OffsetDateTime getExpiresAt() { return this.expiresAt; }
    public Variant getVariant() { return this.variant; }
    public Integer getQuantity() { return this.quantity; }
    public void setStatus(CartItemStatus status) { this.status = status; }
    public BigDecimal getSnapshottedPrice() { return this.snapshottedPrice; }
    public UUID getId() { return this.id; }

    public void setCart(Cart cart) { this.cart = cart; }
    public void setVariant(Variant variant) { this.variant = variant; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public void setSnapshottedPrice(BigDecimal snapshottedPrice) { this.snapshottedPrice = snapshottedPrice; }
    public void setExpiresAt(OffsetDateTime expiresAt) { this.expiresAt = expiresAt; }
}
