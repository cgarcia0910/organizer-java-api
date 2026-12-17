CREATE TABLE public.calculation_scenario (
                                  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                  tenant_id UUID NOT NULL,
                                  name VARCHAR NOT NULL,
                                  description VARCHAR,
                                  CONSTRAINT fk_calculation_scenario_tenant
                                      FOREIGN KEY (tenant_id) REFERENCES public.tenants(id)
);

CREATE TABLE public.calculation_rules (
                                  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                  tenant_id UUID NOT NULL,
                                  name VARCHAR NOT NULL,
                                  description VARCHAR NOT NULL,
                                  rule_type VARCHAR NOT NULL CHECK (rule_type IN ('HARD', 'SOFT')),
                                  rule_entity VARCHAR NOT NULL CHECK (rule_entity IN ('TEACHER', 'SUBJECT', 'GROUP_SUBJECT_TEACHER')),
                                  CONSTRAINT fk_calculation_rules_tenant
                                      FOREIGN KEY (tenant_id) REFERENCES public.tenants(id)
);


CREATE TABLE public.calculation_rules_params (
                                  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                  rule_id UUID NOT NULL,
                                  name VARCHAR NOT NULL,
                                  description VARCHAR,
                                  param_type VARCHAR NOT NULL,
                                  CONSTRAINT fk_calculation_rules_params_calculation_rules
                                      FOREIGN KEY (rule_id) REFERENCES public.calculation_rules(id)
);

CREATE TABLE public.calculation_scenario_rules (
                                  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                  tenant_id UUID NOT NULL,
                                  rule_id UUID NOT NULL,
                                  CONSTRAINT fk_calculation_scenario_rules_tenant
                                      FOREIGN KEY (tenant_id) REFERENCES public.tenants(id),
                                  CONSTRAINT fk_calculation_scenario_rules_calculation_rules
                                    FOREIGN KEY (rule_id) REFERENCES public.calculation_rules(id)
);

CREATE TABLE public.calculation_scenario_rules_params (
                                  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                  tenant_id UUID NOT NULL,
                                  calculation_scenario_rules_id UUID NOT NULL,
                                  rule_id UUID NOT NULL,
                                  param_id UUID NOT NULL,
                                  value JSONB,
                                  CONSTRAINT fk_calculation_scenario_rules_params_tenant
                                      FOREIGN KEY (tenant_id) REFERENCES public.tenants(id),
                                  CONSTRAINT fk_calculation_scenario_rules_params_calculation_rules
                                    FOREIGN KEY (rule_id) REFERENCES public.calculation_rules(id),
                                CONSTRAINT fk_calculation_scenario_rules_params_calculation_rules_params
                                    FOREIGN KEY (param_id) REFERENCES public.calculation_rules_params(id)
);