package com.example.api.catalog.service;

import com.example.api.auth.TenantContext;
import com.example.api.catalog.entity.Course;
import com.example.api.catalog.entity.Subject;
import com.example.api.catalog.entity.Teacher;
import com.example.api.catalog.exception.ResourceNotFoundException;
import com.example.api.catalog.mapper.TeacherMapper;
import com.example.api.catalog.repository.CoursesRepository;
import com.example.api.catalog.repository.SubjectRepository;
import com.example.api.catalog.repository.TeacherRepository;
import com.example.dto.academiccatalog.TeacherPage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class QueriesService {
    private final TeacherRepository teacherRepository;
    private final CoursesRepository coursesRepository;
    private final SubjectRepository subjectRepository;

    public QueriesService(TeacherRepository teacherRepository, CoursesRepository coursesRepository,
                          SubjectRepository subjectRepository) {
        this.teacherRepository = teacherRepository;
        this.coursesRepository = coursesRepository;
        this.subjectRepository = subjectRepository;
    }

    public TeacherPage listTeachersForSubject(UUID courseId, UUID subjectId, Integer page, Integer size) {
        UUID tenantId = TenantContext.getTenantId();

        Course course = coursesRepository.findByIdAndTenantId(courseId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado"));
        Subject subject = subjectRepository.findByIdAndTenantIdAndCourseId(subjectId, tenantId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Asignatura no encontrada en el curso"));

        Pageable pageable = PageRequest.of(page, size, Sort.by("lastName", "firstName"));

        // Una habilitación solo es efectiva si el curso y la asignatura están activos.
        if (!"ACTIVE".equals(course.getStatus()) || !"ACTIVE".equals(subject.getStatus())) {
            return new TeacherPage(List.of(), page, size, 0, 0);
        }

        Page<Teacher> teachers = teacherRepository.findEffectiveTeachersForSubject(
                tenantId, courseId, subjectId, pageable);

        return new TeacherPage(
                teachers.getContent().stream().map(TeacherMapper::toDto).toList(),
                teachers.getNumber(),
                teachers.getSize(),
                (int) teachers.getTotalElements(),
                teachers.getTotalPages()
        );
    }
}
