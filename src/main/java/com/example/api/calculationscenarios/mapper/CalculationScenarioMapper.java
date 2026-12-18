package com.example.api.calculationscenarios.mapper;

import com.example.api.calculationscenarios.entity.CalculationScenario;
import com.example.api.calculationscenarios.entity.CalculationScenarioGroup;
import com.example.api.catalog.entity.Course;
import com.example.api.catalog.entity.Subject;
import com.example.api.catalog.entity.Teacher;
import com.example.dto.calculationscenarios.Scenario;
import com.example.dto.calculationscenarios.ScenarioGroup;
import com.example.dto.calculationscenarios.SubjectAssignment;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CalculationScenarioMapper {

    public Scenario toScenario(CalculationScenario scenario) {
        return new Scenario()
                .id(scenario.getId())
                .name(scenario.getName())
                .description(scenario.getDescription());
    }

    public ScenarioGroup toScenarioGroup(CalculationScenarioGroup group, Course course, List<SubjectAssignment> assignments) {
        return new ScenarioGroup()
                .id(group.getId())
                .name(group.getName())
                .course(toCourse(course))
                .subjectAssignments(assignments);
    }

    public SubjectAssignment toSubjectAssignment(Subject subject, Teacher teacher) {
        return new SubjectAssignment(toSubject(subject), toTeacher(teacher));
    }

    private com.example.dto.calculationscenarios.Course toCourse(Course course) {
        return new com.example.dto.calculationscenarios.Course()
                .id(course.getId())
                .name(course.getName());
    }

    private com.example.dto.calculationscenarios.Subject toSubject(Subject subject) {
        return new com.example.dto.calculationscenarios.Subject()
                .id(subject.getId())
                .name(subject.getName());
    }

    private com.example.dto.calculationscenarios.Teacher toTeacher(Teacher teacher) {
        return new com.example.dto.calculationscenarios.Teacher()
                .id(teacher.getId())
                .name(teacher.getFirstName() + " " + teacher.getLastName());
    }
}
