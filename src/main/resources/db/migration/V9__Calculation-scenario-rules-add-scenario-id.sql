ALTER TABLE public.calculation_scenario_rules
ADD COLUMN scenario_id UUID NOT NULL
REFERENCES public.calculation_scenario(id);
