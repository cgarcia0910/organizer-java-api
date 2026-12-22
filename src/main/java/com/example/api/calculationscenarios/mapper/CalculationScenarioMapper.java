package com.example.api.calculationscenarios.mapper;

import com.example.api.calculationscenarios.entity.CalculationRule;
import com.example.api.calculationscenarios.entity.CalculationRuleParam;
import com.example.api.calculationscenarios.entity.CalculationScenario;
import com.example.api.calculationscenarios.entity.CalculationScenarioGroup;
import com.example.api.calculationscenarios.entity.CalculationScenarioRule;
import com.example.api.catalog.entity.Course;
import com.example.api.catalog.entity.Subject;
import com.example.api.catalog.entity.Teacher;
import com.example.dto.calculationscenarios.Rule;
import com.example.dto.calculationscenarios.RuleParam;
import com.example.dto.calculationscenarios.Scenario;
import com.example.dto.calculationscenarios.ScenarioGroup;
import com.example.dto.calculationscenarios.ScenarioRule;
import com.example.dto.calculationscenarios.ScenarioRuleParam;
import com.example.dto.calculationscenarios.SubjectAssignment;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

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

    public Rule toRule(CalculationRule rule, List<CalculationRuleParam> params) {
        return new Rule()
                .id(rule.getId())
                .name(rule.getName())
                .description(rule.getDescription())
                .ruleType(rule.getRuleType())
                .ruleEntity(rule.getRuleEntity())
                .params(params.stream().map(this::toRuleParam).toList());
    }

    public ScenarioRule toScenarioRule(CalculationScenarioRule scenarioRule, CalculationRule rule,
                                       List<CalculationRuleParam> params, Map<UUID, JsonNode> valuesByParamId) {
        return new ScenarioRule()
                .id(scenarioRule.getId())
                .ruleId(rule.getId())
                .name(rule.getName())
                .description(rule.getDescription())
                .ruleType(rule.getRuleType())
                .ruleEntity(rule.getRuleEntity())
                .params(params.stream()
                        .map(p -> toScenarioRuleParam(p, valuesByParamId.get(p.getId())))
                        .toList());
    }

    private RuleParam toRuleParam(CalculationRuleParam param) {
        return new RuleParam()
                .id(param.getId())
                .name(param.getName())
                .description(param.getDescription())
                .paramType(param.getParamType());
    }

    private ScenarioRuleParam toScenarioRuleParam(CalculationRuleParam param, JsonNode value) {
        return new ScenarioRuleParam()
                .paramId(param.getId())
                .name(param.getName())
                .description(param.getDescription())
                .paramType(param.getParamType())
                .value(toPlainValue(value));
    }

    // Convert the JSON tree to plain Java values; serializing a JsonNode directly
    // exposes its internal bean properties (array, empty, nodeType...) instead of the JSON.
    private Object toPlainValue(JsonNode value) {
        return value == null ? null : VALUE_MAPPER.convertValue(value, Object.class);
    }

    private static final ObjectMapper VALUE_MAPPER = new ObjectMapper();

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
