ALTER TABLE public.calculation_scenario_groups
ADD COLUMN scenario_id UUID NOT NULL
REFERENCES public.calculation_scenario(id);

ALTER TABLE public.calculation_scenario_groups_subject_assignment
ADD CONSTRAINT pk_group_subject_teacher
PRIMARY KEY (group_id, subject_id, teacher_id);