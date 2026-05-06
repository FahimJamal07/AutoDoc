package com.autodoc.controller;

import com.autodoc.dto.readme.ReadmeDownloadRequest;
import com.autodoc.dto.readme.ReadmeGenerationRequest;
import com.autodoc.dto.readme.ReadmeGenerationResponse;
import com.autodoc.dto.readme.ReadmeHistoryEntry;
import com.autodoc.dto.readme.ReadmePreviewResponse;
import com.autodoc.dto.readme.ReadmeRetrieveResponse;
import com.autodoc.dto.readme.ReadmeSectionUpdate;
import com.autodoc.dto.readme.ReadmeUpdateRequest;
import com.autodoc.service.ReadmeGenerationService;
import com.autodoc.service.ReadmeService;
import com.autodoc.util.MarkdownValidator;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReadmeController Unit Tests")
class ReadmeControllerTest {

    @Mock
    private ReadmeService readmeService;

    @Mock
    private ReadmeGenerationService readmeGenerationService;

    @InjectMocks
    private ReadmeController readmeController;

    private ReadmeRetrieveResponse readmeResponse;

    @BeforeEach
    void setUp() {
        readmeResponse = ReadmeRetrieveResponse.builder()
            .id(10L)
            .projectId(100L)
            .title("Project README")
            .markdownContent("# Title")
            .versionNumber(2)
            .updatedAt(Instant.now())
            .etag("etag-1")
            .build();
    }

    @Test
    @DisplayName("Should generate README via generation service")
    void generate_ShouldReturnOk() {
        ReadmeGenerationRequest request = ReadmeGenerationRequest.builder()
            .projectId(100L)
            .projectName("My Project")
            .primaryLanguage("Java")
            .build();

        ReadmeGenerationResponse generationResponse = ReadmeGenerationResponse.builder()
            .projectId(100L)
            .status("SUCCESS")
            .readmeContent("# README")
            .generatedAt(Instant.now())
            .build();

        when(readmeGenerationService.generateReadme(eq(request))).thenReturn(generationResponse);

        ResponseEntity<ReadmeGenerationResponse> response = readmeController.generate(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("SUCCESS", response.getBody().getStatus());
        verify(readmeGenerationService).generateReadme(eq(request));
    }

    @Test
    @DisplayName("Should return README by id")
    void getReadme_ShouldReturnOk() {
        when(readmeService.getReadmeById(10L)).thenReturn(readmeResponse);

        ResponseEntity<ReadmeRetrieveResponse> response = readmeController.getReadme(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Project README", response.getBody().getTitle());
    }

    @Test
    @DisplayName("Should update README")
    void updateReadme_ShouldReturnOk() {
        ReadmeUpdateRequest request = new ReadmeUpdateRequest();
        request.setMarkdownContent("# Updated");
        request.setEtag("etag-1");

        when(readmeService.updateReadme(10L, request)).thenReturn(readmeResponse);

        ResponseEntity<ReadmeRetrieveResponse> response = readmeController.updateReadme(10L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(readmeService).updateReadme(10L, request);
    }

    @Test
    @DisplayName("Should return paginated history")
    void getHistory_ShouldReturnOk() {
        ReadmeHistoryEntry entry = ReadmeHistoryEntry.builder()
            .historyId(1L)
            .status("COMPLETED")
            .build();
        Page<ReadmeHistoryEntry> page = new PageImpl<>(List.of(entry), PageRequest.of(0, 20), 1);

        when(readmeService.getHistory(eq(10L), any())).thenReturn(page);

        ResponseEntity<Page<ReadmeHistoryEntry>> response = readmeController.getHistory(10L, PageRequest.of(0, 20));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getTotalElements());
    }

    @Test
    @DisplayName("Should download README with attachment headers")
    void downloadReadme_ShouldReturnAttachment() {
        ReadmeDownloadRequest request = ReadmeDownloadRequest.builder()
            .format("md")
            .includeMetadata(false)
            .includeToc(true)
            .build();

        when(readmeService.downloadReadme(10L, request))
            .thenReturn(new ByteArrayResource("# R".getBytes()));

        ResponseEntity<org.springframework.core.io.Resource> response = readmeController.downloadReadme(10L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getHeaders().containsKey(HttpHeaders.CONTENT_DISPOSITION));
        assertEquals("text/markdown", response.getHeaders().getContentType().toString());
    }

    @Test
    @DisplayName("Should return preview")
    void getPreview_ShouldReturnOk() {
        ReadmePreviewResponse preview = ReadmePreviewResponse.builder()
            .readmeId(10L)
            .projectId(100L)
            .title("Preview")
            .htmlContent("<h1>Preview</h1>")
            .build();

        when(readmeService.getPreview(10L)).thenReturn(preview);

        ResponseEntity<ReadmePreviewResponse> response = readmeController.getPreview(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Preview", response.getBody().getTitle());
    }

    @Test
    @DisplayName("Should update section")
    void updateSection_ShouldReturnOk() {
        ReadmeSectionUpdate sectionUpdate = ReadmeSectionUpdate.builder()
            .sectionHeading("## Usage")
            .sectionContent("Run this")
            .build();

        when(readmeService.updateSection(10L, sectionUpdate)).thenReturn(readmeResponse);

        ResponseEntity<ReadmeRetrieveResponse> response = readmeController.updateSection(10L, sectionUpdate);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(readmeService).updateSection(10L, sectionUpdate);
    }

    @Test
    @DisplayName("Should validate markdown")
    void validateMarkdown_ShouldReturnValidationResult() {
        MarkdownValidator.ValidationResult validationResult = MarkdownValidator.ValidationResult.builder()
            .isValid(true)
            .build();

        when(readmeService.validateMarkdown("# Ok")).thenReturn(validationResult);

        ResponseEntity<MarkdownValidator.ValidationResult> response = readmeController.validateMarkdown("# Ok");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isValid());
    }
}
