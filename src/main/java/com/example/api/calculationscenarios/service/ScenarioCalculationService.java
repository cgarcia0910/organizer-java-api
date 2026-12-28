package com.example.api.calculationscenarios.service;

import com.example.api.auth.TenantContext;
import com.example.api.catalog.entity.Habilitations;
import com.example.api.catalog.entity.Subject;
import com.example.api.catalog.exception.ConflictException;
import com.example.api.catalog.repository.HabilitationsRepository;
import com.example.api.catalog.repository.SubjectRepository;
import com.example.dto.calculationscenarios.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ScenarioCalculationService {

    private static final String SOLVER_URL = "http://localhost:8082/";
    private static final List<String> DAYS = List.of("Lunes", "Martes", "Miércoles", "Jueves", "Viernes");

    private final CalculationScenarioService scenarioService;
    private final SubjectRepository subjectRepository;
    private final HabilitationsRepository habilitationsRepository;
    private final RestClient solver;

    public ScenarioCalculationService(CalculationScenarioService scenarioService,
                                      SubjectRepository subjectRepository,
                                      HabilitationsRepository habilitationsRepository) {
        this.scenarioService = scenarioService;
        this.subjectRepository = subjectRepository;
        this.habilitationsRepository = habilitationsRepository;
        // HTTP/1.1: el cliente del JDK intenta subir a h2c y uvicorn pierde el cuerpo.
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setReadTimeout(Duration.ofSeconds(90));
        this.solver = RestClient.builder().requestFactory(factory).build();
    }

    public List<CourseTimetable> calculate(UUID scenarioId) {
        List<ScenarioGroup> groups = scenarioService.listScenarioGroups(scenarioId).stream()
                .sorted(Comparator.comparing((ScenarioGroup g) -> g.getCourse().getName())
                        .thenComparing(g -> g.getCourse().getId())
                        .thenComparing(ScenarioGroup::getName))
                .toList();
        if (groups.isEmpty()) {
            return List.of();
        }

        List<SolverAssignment> solution = solver.post()
                .uri(SOLVER_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new Payload(groups).courses)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
        if (solution == null || solution.isEmpty()) {
            throw new ConflictException("No se encontró un horario factible para el escenario");
        }
        return new Payload(groups).toTimetable(solution);
    }

    /**
     * Traduce los UUID a los enteros que espera el solver. El solver exige que los ids de asignaturas
     * y profesores sean consecutivos, así que se numeran desde 1 según aparecen en los grupos.
     */
    private class Payload {
        private final Ids courseIds = new Ids();
        private final Ids groupIds = new Ids();
        private final Ids subjectIds = new Ids();
        private final Ids teacherIds = new Ids();
        private final List<SolverCourseWithGroups> courses = new ArrayList<>();
        private final List<ScenarioGroup> groups;

        Payload(List<ScenarioGroup> groups) {
            this.groups = groups;
            UUID tenantId = TenantContext.getTenantId();
            List<SubjectAssignment> assignments = groups.stream()
                    .flatMap(g -> g.getSubjectAssignments().stream()).toList();
            assignments.forEach(a -> {
                subjectIds.of(a.getSubject().getId());
                teacherIds.of(a.getTeacher().getId());
            });
            Map<UUID, Subject> subjects = subjectRepository
                    .findAllById(assignments.stream().map(a -> a.getSubject().getId()).toList())
                    .stream().collect(Collectors.toMap(Subject::getId, Function.identity()));
            Map<UUID, List<SolverHabilitation>> habilitations = habilitations(tenantId, subjects);

            Map<com.example.dto.calculationscenarios.Course, List<SolverGroup>> byCourse = new LinkedHashMap<>();
            for (ScenarioGroup group : groups) {
                byCourse.computeIfAbsent(group.getCourse(), c -> new ArrayList<>()).add(new SolverGroup(
                        groupIds.of(group.getId()),
                        group.getName(),
                        group.getSubjectAssignments().stream().map(a -> {
                            Subject subject = subjects.get(a.getSubject().getId());
                            var teacher = a.getTeacher();
                            return new SolverTeacherAssignment(
                                    new SolverTeacher(teacherIds.of(teacher.getId()), teacher.getName(),
                                            habilitations.getOrDefault(teacher.getId(), List.of())),
                                    new SolverSubject(subjectIds.of(subject.getId()), subject.getName(),
                                            subject.getHoursPerWeek(), subject.getMaxHoursPerDay()));
                        }).toList()));
            }
            byCourse.forEach((course, solverGroups) -> courses.add(new SolverCourseWithGroups(
                    new SolverRef(courseIds.of(course.getId()), course.getName()), solverGroups)));
        }

        /** Habilitaciones activas por profesor, una por curso, limitadas a las asignaturas del escenario. */
        private Map<UUID, List<SolverHabilitation>> habilitations(UUID tenantId, Map<UUID, Subject> subjects) {
            Map<UUID, String> courseNames = groups.stream().map(ScenarioGroup::getCourse).distinct()
                    .collect(Collectors.toMap(c -> c.getId(), c -> c.getName()));
            Ids habilitationIds = new Ids();
            return habilitationsRepository.findAll((root, query, cb) -> cb.and(
                            cb.equal(root.get("tenantId"), tenantId),
                            cb.equal(root.get("status"), "ACTIVE")))
                    .stream()
                    .filter(h -> subjects.containsKey(h.getSubjectId()))
                    .collect(Collectors.groupingBy(Habilitations::getTeacherId,
                            Collectors.collectingAndThen(
                                    Collectors.groupingBy(Habilitations::getCourseId),
                                    byCourse -> byCourse.entrySet().stream().map(e -> new SolverHabilitation(
                                            habilitationIds.of(e.getValue().getFirst().getId()),
                                            courseNames.get(e.getKey()),
                                            new SolverCourseRef(courseIds.of(e.getKey())),
                                            e.getValue().stream().map(h -> new SolverRef(
                                                    subjectIds.of(h.getSubjectId()),
                                                    subjects.get(h.getSubjectId()).getName())).toList()
                                    )).toList())));
        }

        List<CourseTimetable> toTimetable(List<SolverAssignment> solution) {
            Map<Integer, List<SolverAssignment>> byGroup = solution.stream()
                    .sorted(Comparator.comparingInt(SolverAssignment::day).thenComparingInt(SolverAssignment::hour))
                    .collect(Collectors.groupingBy(SolverAssignment::groupId));

            Map<UUID, CourseTimetable> result = new LinkedHashMap<>();
            for (ScenarioGroup group : groups) {
                Map<Integer, SubjectAssignment> bySubject = group.getSubjectAssignments().stream()
                        .collect(Collectors.toMap(a -> subjectIds.of(a.getSubject().getId()), Function.identity()));
                List<TimetableEntry> entries = byGroup.getOrDefault(groupIds.of(group.getId()), List.of()).stream()
                        .map(s -> {
                            SubjectAssignment a = bySubject.get(s.subjectId());
                            return new TimetableEntry(s.day(), DAYS.get(s.day()), s.hour(),
                                    (s.hour() + 1) + "ª Hora", a.getSubject(), a.getTeacher());
                        }).toList();
                var course = group.getCourse();
                result.computeIfAbsent(course.getId(),
                                id -> new CourseTimetable(id, course.getName(), new ArrayList<>()))
                        .addGruposItem(new GroupTimetable(group.getId(), group.getName(), entries));
            }
            return List.copyOf(result.values());
        }
    }

    private static class Ids {
        private final Map<UUID, Integer> ids = new HashMap<>();

        int of(UUID uuid) {
            return ids.computeIfAbsent(uuid, k -> ids.size() + 1);
        }
    }

    // Contrato del solver
    record SolverRef(int id, String name) {
    }

    record SolverSubject(int id, String name, int hoursPerWeek, int maxDailyWorkload) {
    }

    record SolverCourseRef(int id) {
    }

    record SolverHabilitation(int id, String name, SolverCourseRef course, List<SolverRef> subjects) {
    }

    record SolverTeacher(int id, String name, List<SolverHabilitation> habilitations) {
    }

    record SolverTeacherAssignment(SolverTeacher teacher, SolverSubject subject) {
    }

    record SolverGroup(int id, String groupName, List<SolverTeacherAssignment> teacherAssignments) {
    }

    record SolverCourseWithGroups(SolverRef course, List<SolverGroup> groups) {
    }

    record SolverAssignment(@JsonProperty("group_id") int groupId, @JsonProperty("subject_id") int subjectId,
                            int day, int hour) {
    }
}
