ALTER TABLE public.calculation_rules
DROP CONSTRAINT fk_calculation_rules_tenant,
DROP COLUMN tenant_id;

