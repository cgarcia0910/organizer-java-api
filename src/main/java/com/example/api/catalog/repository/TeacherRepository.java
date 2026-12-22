package com.example.api.catalog.repository;
import com.example.api.catalog.entity.Teacher;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface TeacherRepository extends JpaRepository<Teacher, UUID>, JpaSpecificationExecutor<Teacher> {
    Optional<Teacher> findByIdAndTenantId(UUID id, UUID tenantId);

    @Query("""
            select t from Teacher t
            where t.tenantId = :tenantId
              and t.status = 'ACTIVE'
              and t.id in (
                  select h.teacherId from Habilitations h
                  where h.tenantId = :tenantId
                    and h.courseId = :courseId
                    and h.subjectId = :subjectId
                    and h.status = 'ACTIVE')
            """)
    Page<Teacher> findEffectiveTeachersForSubject(@Param("tenantId") UUID tenantId,
                                                  @Param("courseId") UUID courseId,
                                                  @Param("subjectId") UUID subjectId,
                                                  Pageable pageable);

    Optional<Teacher> getByTenantIdAndEmailIgnoreCase(UUID tenantId, @NotNull @Size(max = 254) @Email String email);
}
