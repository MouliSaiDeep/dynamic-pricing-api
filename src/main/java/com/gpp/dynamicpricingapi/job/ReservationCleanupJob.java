package com.gpp.dynamicpricingapi.job;

import com.gpp.dynamicpricingapi.entity.CartItem;
import com.gpp.dynamicpricingapi.entity.enums.CartItemStatus;
import com.gpp.dynamicpricingapi.repository.CartItemRepository;
import com.gpp.dynamicpricingapi.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@RequiredArgsConstructor
public class ReservationCleanupJob {

    private static final Logger log = LoggerFactory.getLogger(ReservationCleanupJob.class);

    private final CartItemRepository cartItemRepository;
    private final InventoryService inventoryService;

    @Scheduled(fixedRate = 60000) // Run every 60 seconds
    @Transactional
    public void cleanupExpiredReservations() {
        log.info("Running Reservation Cleanup Job...");

        List<CartItem> expiredItems = cartItemRepository.findAll().stream()
                .filter(item -> item.getStatus() == CartItemStatus.RESERVED
                        && item.getExpiresAt() != null
                        && item.getExpiresAt().isBefore(OffsetDateTime.now()))
                .toList();

        for (CartItem item : expiredItems) {
            log.info("Releasing expired cart item with Variant ID: {}", item.getVariant().getId());
            inventoryService.releaseInventory(item.getVariant().getId(), item.getQuantity());
            
            // Mark as expired so it's not processed again
            item.setStatus(CartItemStatus.EXPIRED);
            cartItemRepository.save(item);
        }
        
        log.info("Finished Reservation Cleanup Job. Released {} items.", expiredItems.size());
    }
}
