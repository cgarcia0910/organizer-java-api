package com.example.api.catalog.controller;

import com.example.api.academiccatalog.QueriesApi;
import com.example.api.catalog.service.QueriesService;
import com.example.dto.academiccatalog.TeacherPage;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class QueriesController implements QueriesApi {
    private final QueriesService queriesService;

    public QueriesController(QueriesService queriesService) {
        this.queriesService = queriesService;
    }

    @Override
    @PreAuthorize("hasAnyRole('CATALOG_ADMIN','CATALOG_EDITOR','CATALOG_READER')")
    public ResponseEntity<TeacherPage> listTeachersForSubject(UUID courseId, UUID subjectId, Integer page, Integer size) {
        return ResponseEntity.ok(this.queriesService.listTeachersForSubject(courseId, subjectId, page, size));
    }
}
