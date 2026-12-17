package com.example.api.catalog.mapper;

import com.example.api.catalog.entity.Subject;
import com.example.dto.academiccatalog.SubjectStatus;
import org.springframework.stereotype.Component;

@Component
public class SubjectMapper {
    public com.example.dto.academiccatalog.Subject toDto(Subject subject) {
        com.example.dto.academiccatalog.Subject dto = new com.example.dto.academiccatalog.Subject();
        dto.setId(subject.getId());
        dto.setCourseId(subject.getCourseId());
        dto.setCode(subject.getCode());
        dto.setName(subject.getName());
        dto.setHoursPerWeek(subject.getHoursPerWeek());
        dto.setMaxHoursPerDay(subject.getMaxHoursPerDay());
        dto.setDescription(subject.getDescription());
        dto.setStatus(SubjectStatus.fromValue(subject.getStatus()));
        dto.setCreatedAt(subject.getCreatedAt());
        dto.setUpdatedAt(subject.getUpdatedAt());
        return dto;
    }
}
