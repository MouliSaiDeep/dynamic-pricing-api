package com.gpp.dynamicpricingapi.service;

import com.gpp.dynamicpricingapi.entity.Inventory;
import com.gpp.dynamicpricingapi.exception.InsufficientStockException;
import com.gpp.dynamicpricingapi.exception.ResourceNotFoundException;
import com.gpp.dynamicpricingapi.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    @Transactional
    public void reserveInventory(UUID variantId, int quantity) {
        Inventory inventory = inventoryRepository.findByVariantIdWithPessimisticLock(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for variant ID: " + variantId));

        if (inventory.getAvailableQuantity() < quantity) {
            throw new InsufficientStockException("Not enough stock available for variant ID: " + variantId);
        }

        inventory.setReservedQuantity(inventory.getReservedQuantity() + quantity);
        inventoryRepository.save(inventory);
    }

    @Transactional
    public void releaseInventory(UUID variantId, int quantity) {
        Inventory inventory = inventoryRepository.findByVariantIdWithPessimisticLock(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for variant ID: " + variantId));

        if (inventory.getReservedQuantity() < quantity) {
             inventory.setReservedQuantity(0);
        } else {
             inventory.setReservedQuantity(inventory.getReservedQuantity() - quantity);
        }
        
        inventoryRepository.save(inventory);
    }

    @Transactional
    public void deductInventory(UUID variantId, int quantity) {
        Inventory inventory = inventoryRepository.findByVariantIdWithPessimisticLock(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for variant ID: " + variantId));

        if (inventory.getReservedQuantity() < quantity || inventory.getStockQuantity() < quantity) {
            throw new InsufficientStockException("Invalid stock state for deduction on variant ID: " + variantId);
        }

        inventory.setStockQuantity(inventory.getStockQuantity() - quantity);
        inventory.setReservedQuantity(inventory.getReservedQuantity() - quantity);
        inventoryRepository.save(inventory);
    }
}
