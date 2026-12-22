package com.example.api.catalog.mapper;

import com.example.api.catalog.entity.Course;
import com.example.dto.academiccatalog.CourseStatus;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {
    public com.example.dto.academiccatalog.Course toDto(Course course) {
        com.example.dto.academiccatalog.Course dto = new com.example.dto.academiccatalog.Course();
        dto.setId(course.getId());
        dto.setCode(course.getCode());
        dto.setName(course.getName());
        dto.setDescription(course.getDescription());
        dto.setStatus(CourseStatus.fromValue(course.getStatus()));
        dto.setCreatedAt(course.getCreatedAt());
        dto.setUpdatedAt(course.getUpdatedAt());
        return dto;
    }
}
