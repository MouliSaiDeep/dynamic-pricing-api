package com.gpp.dynamicpricingapi.service;

import com.gpp.dynamicpricingapi.dto.PriceCalculationResponseDTO;
import com.gpp.dynamicpricingapi.entity.PricingRule;
import com.gpp.dynamicpricingapi.entity.Product;
import com.gpp.dynamicpricingapi.entity.Variant;
import com.gpp.dynamicpricingapi.exception.ResourceNotFoundException;
import com.gpp.dynamicpricingapi.repository.PricingRuleRepository;
import com.gpp.dynamicpricingapi.repository.VariantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PricingServiceTest {

    @Mock
    private VariantRepository variantRepository;

    @Mock
    private PricingRuleRepository pricingRuleRepository;

    @InjectMocks
    private PricingService pricingService;

    private Variant testVariant;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setId(UUID.randomUUID());
        testProduct.setBasePrice(new BigDecimal("100.00"));
        
        testVariant = new Variant();
        testVariant.setId(UUID.randomUUID());
        testVariant.setProduct(testProduct);
        testVariant.setPriceAdjustment(new BigDecimal("10.00")); // Base = 110.00
    }

    @Test
    void calculatePrice_WithNoRules_ReturnsBasePricePlusAdjustment() {
        when(variantRepository.findById(testVariant.getId())).thenReturn(Optional.of(testVariant));
        when(pricingRuleRepository.findAllByActiveTrueOrderByPriorityAsc()).thenReturn(new ArrayList<>());

        PriceCalculationResponseDTO result = pricingService.calculatePrice(testVariant.getId(), 1, null, null);

        assertEquals(0, new BigDecimal("110.00").compareTo(result.finalPrice()));
        assertEquals(new BigDecimal("110.00"), result.originalPrice());
        assertEquals(0, result.appliedDiscounts().size());
    }

    @Test
    void calculatePrice_WithPercentageRule_AppliesDiscount() {
        PricingRule rule = new PricingRule();
        rule.setName("10% Off Promo");
        rule.setRuleType("PROMO_CODE");
        rule.setDiscountType("PERCENTAGE");
        rule.setDiscountAmount(new BigDecimal("10.00"));
        rule.setConditions(Map.of("promoCode", "SAVE10"));

        when(variantRepository.findById(testVariant.getId())).thenReturn(Optional.of(testVariant));
        when(pricingRuleRepository.findAllByActiveTrueOrderByPriorityAsc()).thenReturn(Collections.singletonList(rule));

        PriceCalculationResponseDTO result = pricingService.calculatePrice(testVariant.getId(), 1, null, "SAVE10");

        // Base price 110.00 * 10% = 11.00 discount -> 99.00
        assertEquals(0, new BigDecimal("99.00").compareTo(result.finalPrice()));
        assertEquals(1, result.appliedDiscounts().size());
        assertEquals("10% Off Promo", result.appliedDiscounts().get(0).ruleName());
    }
}
