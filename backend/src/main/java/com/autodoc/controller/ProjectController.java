package com.autodoc.controller;

import com.autodoc.dto.project.FileUploadResponse;
import com.autodoc.dto.project.ProjectCreateRequest;
import com.autodoc.dto.project.ProjectResponse;
import com.autodoc.dto.project.ProjectUpdateRequest;
import com.autodoc.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    // TODO: Extract userId from JWT token in SecurityContext instead of hardcoded value
    private static final Long CURRENT_USER_ID = 1L;

    @PostMapping
    public ResponseEntity<ProjectResponse> create(@Valid @RequestBody ProjectCreateRequest request) {
        ProjectResponse response = projectService.create(request, CURRENT_USER_ID);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<ProjectResponse>> listPaginated(Pageable pageable) {
        Page<ProjectResponse> projects = projectService.listByUserPaginated(CURRENT_USER_ID, pageable);
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> findById(@PathVariable Long id) {
        ProjectResponse project = projectService.findById(id, CURRENT_USER_ID);
        return ResponseEntity.ok(project);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> update(
        @PathVariable Long id,
        @Valid @RequestBody ProjectUpdateRequest request) {
        ProjectResponse updated = projectService.update(id, request, CURRENT_USER_ID);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        projectService.delete(id, CURRENT_USER_ID);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/upload")
    public ResponseEntity<FileUploadResponse> uploadFiles(
        @PathVariable Long id,
        @RequestParam("file") MultipartFile file) {
        FileUploadResponse response = projectService.uploadFiles(id, file, CURRENT_USER_ID);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }
}
