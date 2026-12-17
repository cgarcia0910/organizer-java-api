CREATE TABLE public.calculation_scenario_groups (
      id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
      tenant_id UUID NOT NULL,
      name VARCHAR NOT NULL,
      course_id UUID NOT NULL,
      CONSTRAINT fk_calculation_scenario_groups_tenant
          FOREIGN KEY (tenant_id) REFERENCES public.tenants(id),
      CONSTRAINT fk_calculation_scenario_groups_courses
            FOREIGN KEY (course_id) REFERENCES public.courses(id)
);

CREATE TABLE public.calculation_scenario_groups_subject_assignment (
      tenant_id UUID NOT NULL,
      group_id UUID NOT NULL,
      subject_id UUID NOT NULL,
      teacher_id UUID NOT NULL,
    CONSTRAINT fk_calculation_scenario_groups_subject_assignment_tenant
        FOREIGN KEY (tenant_id) REFERENCES public.tenants(id),
      CONSTRAINT fk_calculation_scenario_groups_subject_assignment_calculation_scenario_groups
          FOREIGN KEY (group_id) REFERENCES public.calculation_scenario_groups(id),
    CONSTRAINT fk_calculation_scenario_groups_subject_assignment_subjects
                FOREIGN KEY (subject_id) REFERENCES public.subjects(id),
CONSTRAINT fk_calculation_scenario_groups_subject_assignment_teacher
                FOREIGN KEY (teacher_id) REFERENCES public.teachers(id)
);