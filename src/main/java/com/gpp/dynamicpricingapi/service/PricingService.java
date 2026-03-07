package com.gpp.dynamicpricingapi.service;

import com.gpp.dynamicpricingapi.dto.DiscountDetailDTO;
import com.gpp.dynamicpricingapi.dto.PriceCalculationResponseDTO;
import com.gpp.dynamicpricingapi.entity.PricingRule;
import com.gpp.dynamicpricingapi.entity.Variant;
import com.gpp.dynamicpricingapi.exception.ResourceNotFoundException;
import com.gpp.dynamicpricingapi.repository.PricingRuleRepository;
import com.gpp.dynamicpricingapi.repository.VariantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PricingService {

    private final VariantRepository variantRepository;
    private final PricingRuleRepository pricingRuleRepository;

    @Transactional(readOnly = true)
    public PriceCalculationResponseDTO calculatePrice(UUID variantId, int quantity, String userTier, String promoCode) {
        Variant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Variant not found with ID: " + variantId));

        BigDecimal basePrice = variant.getProduct().getBasePrice();
        BigDecimal priceAdjustment = variant.getPriceAdjustment() != null ? variant.getPriceAdjustment() : BigDecimal.ZERO;
        BigDecimal unitPrice = basePrice.add(priceAdjustment);
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal originalTotalPrice = totalPrice;

        List<PricingRule> activeRules = pricingRuleRepository.findAll().stream()
                .filter(PricingRule::getActive)
                .sorted(Comparator.comparingInt(PricingRule::getPriority))
                .toList();

        List<DiscountDetailDTO> appliedDiscounts = new ArrayList<>();

        for (PricingRule rule : activeRules) {
            BigDecimal discount = applyRule(rule, totalPrice, quantity, userTier, promoCode);
            if (discount.compareTo(BigDecimal.ZERO) > 0) {
                totalPrice = totalPrice.subtract(discount);
                if (totalPrice.compareTo(BigDecimal.ZERO) < 0) {
                    totalPrice = BigDecimal.ZERO;
                }
                
                String given = rule.getDiscountType().equals("PERCENTAGE") ? 
                      rule.getDiscountAmount() + "%" : "$" + rule.getDiscountAmount();
                
                appliedDiscounts.add(new DiscountDetailDTO(rule.getName(), discount, given));
            }
            if (totalPrice.compareTo(BigDecimal.ZERO) == 0) break;
        }

        return new PriceCalculationResponseDTO(totalPrice, originalTotalPrice, appliedDiscounts);
    }

    private BigDecimal applyRule(PricingRule rule, BigDecimal currentPrice, int quantity, String userTier, String promoCode) {
        Map<String, Object> conditions = rule.getConditions();
        if (conditions == null) return BigDecimal.ZERO;

        boolean applies = false;
        
        // Check conditions based on ruleType
        switch (rule.getRuleType().toUpperCase()) {
            case "BULK":
                if (conditions.containsKey("min_quantity")) {
                    int minQty = (Integer) conditions.get("min_quantity");
                    if (quantity >= minQty) applies = true;
                }
                break;
            case "USER_TIER":
                if (conditions.containsKey("tier") && userTier != null) {
                    String reqTier = (String) conditions.get("tier");
                    if (reqTier.equalsIgnoreCase(userTier)) applies = true;
                }
                break;
            case "PROMO_CODE":
                if (conditions.containsKey("code") && promoCode != null) {
                    String reqCode = (String) conditions.get("code");
                    if (reqCode.equalsIgnoreCase(promoCode)) applies = true;
                }
                break;
            case "SEASONAL":
                // Assuming active flag handles the timeframe, or we add logic here
                applies = true;
                break;
        }

        if (!applies) return BigDecimal.ZERO;

        BigDecimal discountAmount = rule.getDiscountAmount();
        if ("PERCENTAGE".equalsIgnoreCase(rule.getDiscountType())) {
            return currentPrice.multiply(discountAmount).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else if ("FIXED".equalsIgnoreCase(rule.getDiscountType())) {
            return discountAmount; // Flat discount off the total
        }

        return BigDecimal.ZERO;
    }
}
