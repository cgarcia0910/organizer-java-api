package com.example.api.calculationscenarios.service;

import com.example.api.auth.TenantContext;
import com.example.api.calculationscenarios.entity.CalculationScenario;
import com.example.api.calculationscenarios.entity.CalculationScenarioGroup;
import com.example.api.calculationscenarios.entity.CalculationScenarioGroupSubjectAssignment;
import com.example.api.calculationscenarios.mapper.CalculationScenarioMapper;
import com.example.api.calculationscenarios.repository.CalculationScenarioGroupRepository;
import com.example.api.calculationscenarios.repository.CalculationScenarioGroupSubjectAssignmentRepository;
import com.example.api.calculationscenarios.repository.CalculationScenarioRepository;
import com.example.api.catalog.entity.Course;
import com.example.api.catalog.entity.Subject;
import com.example.api.catalog.entity.Teacher;
import com.example.api.catalog.exception.BadRequestException;
import com.example.api.catalog.exception.ResourceNotFoundException;
import com.example.api.catalog.repository.CoursesRepository;
import com.example.api.catalog.repository.SubjectRepository;
import com.example.api.catalog.repository.TeacherRepository;
import com.example.dto.calculationscenarios.CreateScenarioGroupRequest;
import com.example.dto.calculationscenarios.CreateScenarioRequest;
import com.example.dto.calculationscenarios.CreateSubjectAssignment;
import com.example.dto.calculationscenarios.Scenario;
import com.example.dto.calculationscenarios.ScenarioGroup;
import com.example.dto.calculationscenarios.SubjectAssignment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CalculationScenarioService {

    private final CalculationScenarioRepository scenarioRepository;
    private final CalculationScenarioGroupRepository groupRepository;
    private final CalculationScenarioGroupSubjectAssignmentRepository assignmentRepository;
    private final CoursesRepository coursesRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final CalculationScenarioMapper mapper;

    public CalculationScenarioService(CalculationScenarioRepository scenarioRepository,
                                      CalculationScenarioGroupRepository groupRepository,
                                      CalculationScenarioGroupSubjectAssignmentRepository assignmentRepository,
                                      CoursesRepository coursesRepository,
                                      SubjectRepository subjectRepository,
                                      TeacherRepository teacherRepository,
                                      CalculationScenarioMapper mapper) {
        this.scenarioRepository = scenarioRepository;
        this.groupRepository = groupRepository;
        this.assignmentRepository = assignmentRepository;
        this.coursesRepository = coursesRepository;
        this.subjectRepository = subjectRepository;
        this.teacherRepository = teacherRepository;
        this.mapper = mapper;
    }

    public List<Scenario> listScenarios() {
        UUID tenantId = TenantContext.getTenantId();
        return scenarioRepository.findAllByTenantId(tenantId)
                .stream()
                .map(mapper::toScenario)
                .toList();
    }

    @Transactional
    public Scenario createScenario(CreateScenarioRequest request) {
        CalculationScenario scenario = new CalculationScenario();
        scenario.setTenantId(TenantContext.getTenantId());
        scenario.setName(request.getName());
        scenario.setDescription(request.getDescription());
        return mapper.toScenario(scenarioRepository.save(scenario));
    }

    public List<ScenarioGroup> listScenarioGroups(UUID scenarioId) {
        UUID tenantId = TenantContext.getTenantId();
        findScenarioInTenant(scenarioId, tenantId);

        List<CalculationScenarioGroup> groups = groupRepository.findAllByTenantIdAndScenarioId(tenantId, scenarioId);
        if (groups.isEmpty()) {
            return List.of();
        }

        Set<UUID> groupIds = groups.stream().map(CalculationScenarioGroup::getId).collect(Collectors.toSet());
        Map<UUID, List<CalculationScenarioGroupSubjectAssignment>> assignmentsByGroup =
                assignmentRepository.findAllByTenantIdAndIdGroupIdIn(tenantId, groupIds)
                        .stream()
                        .collect(Collectors.groupingBy(a -> a.getId().getGroupId()));

        List<ScenarioGroup> result = new ArrayList<>();
        for (CalculationScenarioGroup group : groups) {
            Course course = findCourseInTenant(group.getCourseId(), tenantId);
            List<SubjectAssignment> assignments = new ArrayList<>();
            for (CalculationScenarioGroupSubjectAssignment assignment
                    : assignmentsByGroup.getOrDefault(group.getId(), List.of())) {
                Subject subject = findSubjectInCourse(assignment.getId().getSubjectId(), tenantId, group.getCourseId());
                Teacher teacher = findTeacherInTenant(assignment.getId().getTeacherId(), tenantId);
                assignments.add(mapper.toSubjectAssignment(subject, teacher));
            }
            result.add(mapper.toScenarioGroup(group, course, assignments));
        }
        return result;
    }

    @Transactional
    public ScenarioGroup createScenarioGroup(UUID scenarioId, CreateScenarioGroupRequest request) {
        UUID tenantId = TenantContext.getTenantId();
        findScenarioInTenant(scenarioId, tenantId);
        Course course = findCourseInTenant(request.getCourseId(), tenantId);

        Set<UUID> subjectIds = new HashSet<>();
        List<SubjectAssignment> resolved = new ArrayList<>();
        List<CreateSubjectAssignment> requested = request.getSubjectAssignments();
        for (CreateSubjectAssignment item : requested) {
            if (!subjectIds.add(item.getSubjectId())) {
                throw new BadRequestException("Una asignatura no puede aparecer más de una vez en el mismo grupo");
            }
            Subject subject = findSubjectInCourse(item.getSubjectId(), tenantId, course.getId());
            Teacher teacher = findTeacherInTenant(item.getTeacherId(), tenantId);
            resolved.add(mapper.toSubjectAssignment(subject, teacher));
        }

        CalculationScenarioGroup group = new CalculationScenarioGroup();
        group.setTenantId(tenantId);
        group.setName(request.getGroupName());
        group.setCourseId(course.getId());
        group.setScenarioId(scenarioId);
        CalculationScenarioGroup saved = groupRepository.save(group);

        for (CreateSubjectAssignment item : requested) {
            assignmentRepository.save(new CalculationScenarioGroupSubjectAssignment(
                    tenantId, saved.getId(), item.getSubjectId(), item.getTeacherId()));
        }

        return mapper.toScenarioGroup(saved, course, resolved);
    }

    private CalculationScenario findScenarioInTenant(UUID scenarioId, UUID tenantId) {
        return scenarioRepository.findByIdAndTenantId(scenarioId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Escenario no encontrado"));
    }

    private Course findCourseInTenant(UUID courseId, UUID tenantId) {
        return coursesRepository.findByIdAndTenantId(courseId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado"));
    }

    private Subject findSubjectInCourse(UUID subjectId, UUID tenantId, UUID courseId) {
        return subjectRepository.findByIdAndTenantIdAndCourseId(subjectId, tenantId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Asignatura no encontrada en el curso"));
    }

    private Teacher findTeacherInTenant(UUID teacherId, UUID tenantId) {
        return teacherRepository.findByIdAndTenantId(teacherId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Profesor no encontrado"));
    }
}
