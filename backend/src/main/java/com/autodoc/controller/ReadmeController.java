package com.autodoc.controller;

import com.autodoc.dto.readme.ReadmeDownloadRequest;
import com.autodoc.dto.readme.ReadmeHistoryEntry;
import com.autodoc.dto.readme.ReadmePreviewResponse;
import com.autodoc.dto.readme.ReadmeRetrieveResponse;
import com.autodoc.dto.readme.ReadmeSectionUpdate;
import com.autodoc.dto.readme.ReadmeUpdateRequest;
import com.autodoc.service.ReadmeService;
import com.autodoc.util.MarkdownValidator;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.autodoc.dto.readme.ReadmeGenerationRequest;
import com.autodoc.dto.readme.ReadmeGenerationResponse;
import com.autodoc.service.ReadmeGenerationService;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/readme")
@RequiredArgsConstructor
public class ReadmeController {

    private final ReadmeService readmeService;
    private final ReadmeGenerationService readmeGenerationService;

    @PostMapping("/generate")
    public ResponseEntity<ReadmeGenerationResponse> generate(@Valid @RequestBody ReadmeGenerationRequest request) {
        log.info("Generating README for project: {}", request.getProjectId());
        return ResponseEntity.ok(readmeGenerationService.generateReadme(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReadmeRetrieveResponse> getReadme(@PathVariable Long id) {
        return ResponseEntity.ok(readmeService.getReadmeById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReadmeRetrieveResponse> updateReadme(
        @PathVariable Long id,
        @Valid @RequestBody ReadmeUpdateRequest request) {
        return ResponseEntity.ok(readmeService.updateReadme(id, request));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<Page<ReadmeHistoryEntry>> getHistory(
        @PathVariable Long id,
        @PageableDefault(size = 20, page = 0) Pageable pageable) {
        return ResponseEntity.ok(readmeService.getHistory(id, pageable));
    }

    @PostMapping("/{id}/download")
    public ResponseEntity<Resource> downloadReadme(
        @PathVariable Long id,
        @Valid @RequestBody ReadmeDownloadRequest request) {
        Resource resource = readmeService.downloadReadme(id, request);

        String format = request.getFormat().toLowerCase();
        String contentType = switch (format) {
            case "md" -> "text/markdown";
            case "html" -> "text/html";
            case "pdf" -> "application/pdf";
            default -> MediaType.APPLICATION_OCTET_STREAM_VALUE;
        };

        String extension = switch (format) {
            case "md" -> ".md";
            case "html" -> ".html";
            case "pdf" -> ".pdf";
            default -> "";
        };

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(contentType))
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"readme" + extension + "\"")
            .body(resource);
    }

    @GetMapping("/{id}/preview")
    public ResponseEntity<ReadmePreviewResponse> getPreview(@PathVariable Long id) {
        return ResponseEntity.ok(readmeService.getPreview(id));
    }

    @PostMapping("/{id}/sections")
    public ResponseEntity<ReadmeRetrieveResponse> updateSection(
        @PathVariable Long id,
        @Valid @RequestBody ReadmeSectionUpdate sectionUpdate) {
        return ResponseEntity.ok(readmeService.updateSection(id, sectionUpdate));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReadme(@PathVariable Long id) {
        readmeService.deleteReadme(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/project/{projectId}/current")
    public ResponseEntity<ReadmeRetrieveResponse> getCurrentReadme(@PathVariable Long projectId) {
        ReadmeRetrieveResponse response = readmeService.getCurrentReadmeByProject(projectId);
        return response == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/versions")
    public ResponseEntity<List<ReadmeRetrieveResponse>> getVersionHistory(@PathVariable Long id) {
        return ResponseEntity.ok(readmeService.getVersionHistory(id));
    }

    @PostMapping("/{id}/revert/{versionNumber}")
    public ResponseEntity<ReadmeRetrieveResponse> revertToVersion(
        @PathVariable Long id,
        @PathVariable Integer versionNumber) {
        return ResponseEntity.ok(readmeService.revertToVersion(id, versionNumber));
    }

    @PostMapping("/validate")
    public ResponseEntity<MarkdownValidator.ValidationResult> validateMarkdown(@RequestBody String content) {
        return ResponseEntity.ok(readmeService.validateMarkdown(content));
    }
}
