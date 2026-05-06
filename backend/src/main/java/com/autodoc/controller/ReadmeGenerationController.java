package com.autodoc.controller;

import com.autodoc.dto.readme.ReadmeGenerationRequest;
import com.autodoc.dto.readme.ReadmeGenerationResponse;
import com.autodoc.service.ReadmeGenerationService;
import jakarta.validation.Valid;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/readmes")
@RequiredArgsConstructor
public class ReadmeGenerationController {

    private final ReadmeGenerationService readmeGenerationService;

    /**
     * Generate a README for a project synchronously.
     *
     * @param request Generation request with project details
     * @return Generated README content
     */
    @PostMapping("/generate")
    public ResponseEntity<ReadmeGenerationResponse> generateReadme(
        @Valid @RequestBody ReadmeGenerationRequest request) {

        log.info("Received README generation request for project: {}", request.getProjectId());
        ReadmeGenerationResponse response = readmeGenerationService.generateReadme(request);

        if ("SUCCESS".equals(response.getStatus())) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Generate a README asynchronously.
     * Returns 202 Accepted immediately while generation continues.
     *
     * @param request Generation request
     * @return Async generation response
     */
    @PostMapping("/generate/async")
    public ResponseEntity<CompletableFuture<ReadmeGenerationResponse>> generateReadmeAsync(
        @Valid @RequestBody ReadmeGenerationRequest request) {

        log.info("Received async README generation request for project: {}", request.getProjectId());
        CompletableFuture<ReadmeGenerationResponse> future = 
            readmeGenerationService.generateReadmeAsync(request);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(future);
    }

    /**
     * Generate a specific README section.
     *
     * @param projectId Project ID
     * @param section Section name (e.g., "Installation", "Usage")
     * @param projectInfo Context about project
     * @param language Programming language
     * @return Generated section content
     */
    @PostMapping("/{projectId}/sections")
    public ResponseEntity<String> generateSection(
        @PathVariable Long projectId,
        @RequestBody SectionGenerationRequest request) {

        log.info("Generating section '{}' for project: {}", request.getSection(), projectId);

        try {
            String sectionContent = readmeGenerationService.generateSection(
                projectId.toString(),
                request.getSection(),
                request.getProjectInfo(),
                request.getLanguage()
            );

            return ResponseEntity.ok(sectionContent);
        } catch (Exception e) {
            log.error("Error generating section: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Clear cached README for a project.
     *
     * @param projectId Project ID
     * @return Confirmation response
     */
    @PostMapping("/{projectId}/cache/clear")
    public ResponseEntity<String> clearCache(@PathVariable Long projectId) {
        log.info("Clearing cache for project: {}", projectId);
        readmeGenerationService.clearCache(projectId);
        return ResponseEntity.ok("Cache cleared for project: " + projectId);
    }

    /**
     * Clear all cached READMEs.
     * Use with caution!
     *
     * @return Confirmation response
     */
    @PostMapping("/cache/clear-all")
    public ResponseEntity<String> clearAllCache() {
        log.warn("Clearing all README cache");
        readmeGenerationService.clearAllCache();
        return ResponseEntity.ok("All README cache cleared");
    }

    /**
     * Check Ollama service availability.
     *
     * @return Service status
     */
    @GetMapping("/health/ollama")
    public ResponseEntity<String> checkOllamaHealth() {
        return ResponseEntity.ok("README generation service operational");
    }

    /**
     * DTO for section generation request
     */
    public static class SectionGenerationRequest {
        private String section;
        private String projectInfo;
        private String language;

        // Getters and setters
        public String getSection() {
            return section;
        }

        public void setSection(String section) {
            this.section = section;
        }

        public String getProjectInfo() {
            return projectInfo;
        }

        public void setProjectInfo(String projectInfo) {
            this.projectInfo = projectInfo;
        }

        public String getLanguage() {
            return language;
        }

        public void setLanguage(String language) {
            this.language = language;
        }
    }
}
