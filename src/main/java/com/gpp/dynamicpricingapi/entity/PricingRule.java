package com.gpp.dynamicpricingapi.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "pricing_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PricingRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(name = "rule_type", nullable = false)
    private String ruleType; // e.g. SEASONAL, BULK, USER_TIER

    @Column(nullable = false)
    private Integer priority;

    @Column(name = "discount_amount", nullable = false)
    private BigDecimal discountAmount;

    @Column(name = "discount_type", nullable = false)
    private String discountType; // e.g. PERCENTAGE, FIXED

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> conditions;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    public Integer getPriority() { return this.priority; }
    public Boolean getActive() { return this.active; }
    public String getName() { return this.name; }
    public BigDecimal getDiscountAmount() { return this.discountAmount; }
    public String getDiscountType() { return this.discountType; }
    public Map<String, Object> getConditions() { return this.conditions; }
    public String getRuleType() { return this.ruleType; }

    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setRuleType(String ruleType) { this.ruleType = ruleType; }
    public void setConditions(Map<String, Object> conditions) { this.conditions = conditions; }
    public void setDiscountType(String discountType) { this.discountType = discountType; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
    public void setPriority(Integer priority) { this.priority = priority; }
    public void setActive(Boolean active) { this.active = active; }
}
