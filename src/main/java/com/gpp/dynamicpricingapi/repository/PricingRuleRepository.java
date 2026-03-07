package com.gpp.dynamicpricingapi.repository;

import com.gpp.dynamicpricingapi.entity.PricingRule;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PricingRuleRepository extends JpaRepository<PricingRule, UUID> {

    List<PricingRule> findAllByActiveTrueOrderByPriorityAsc();
}
