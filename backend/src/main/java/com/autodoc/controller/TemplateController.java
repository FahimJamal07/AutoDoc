package com.autodoc.controller;

import com.autodoc.dto.template.TemplateCreateRequest;
import com.autodoc.dto.template.TemplatePreviewRequest;
import com.autodoc.dto.template.TemplatePreviewResponse;
import com.autodoc.dto.template.TemplateResponse;
import com.autodoc.dto.template.TemplateUpdateRequest;
import com.autodoc.service.TemplateService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/templates")
public class TemplateController {

    private static final Long CURRENT_USER_ID = 1L;

    private final TemplateService templateService;

    public TemplateController(TemplateService templateService) {
        this.templateService = templateService;
    }

    @GetMapping
    public ResponseEntity<List<TemplateResponse>> listTemplates() {
        return ResponseEntity.ok(templateService.listVisible(CURRENT_USER_ID));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TemplateResponse> getTemplate(@PathVariable Long id) {
        return ResponseEntity.ok(templateService.getById(id, CURRENT_USER_ID));
    }

    @GetMapping("/{id}/versions")
    public ResponseEntity<List<TemplateResponse>> listVersions(@PathVariable Long id) {
        return ResponseEntity.ok(templateService.listVersions(id, CURRENT_USER_ID));
    }

    @PostMapping
    public ResponseEntity<TemplateResponse> createCustomTemplate(@Valid @RequestBody TemplateCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(templateService.createCustom(request, CURRENT_USER_ID));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TemplateResponse> createTemplateVersion(
        @PathVariable Long id,
        @Valid @RequestBody TemplateUpdateRequest request) {
        return ResponseEntity.ok(templateService.createNewVersion(id, request, CURRENT_USER_ID));
    }

    @PostMapping("/preview")
    public ResponseEntity<TemplatePreviewResponse> preview(@Valid @RequestBody TemplatePreviewRequest request) {
        return ResponseEntity.ok(templateService.preview(request, CURRENT_USER_ID));
    }
}
