INSERT INTO pricing_rules (id, name, rule_type, priority, discount_amount, discount_type, conditions, active) VALUES 
(gen_random_uuid(), 'Bulk Discount 10+', 'BULK', 1, 10.00, 'PERCENTAGE', '{"min_quantity": 10}'::jsonb, true),
(gen_random_uuid(), 'VIP Tier Discount', 'USER_TIER', 2, 5.00, 'PERCENTAGE', '{"tier": "VIP"}'::jsonb, true),
(gen_random_uuid(), 'Welcome Promo', 'PROMO_CODE', 3, 100.00, 'FIXED', '{"code": "WELCOME10"}'::jsonb, true);
