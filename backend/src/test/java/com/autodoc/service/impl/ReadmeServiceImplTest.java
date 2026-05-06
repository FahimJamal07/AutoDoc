package com.autodoc.service.impl;

import com.autodoc.dto.readme.ReadmeDownloadRequest;
import com.autodoc.dto.readme.ReadmeRetrieveResponse;
import com.autodoc.dto.readme.ReadmeUpdateRequest;
import com.autodoc.entity.Project;
import com.autodoc.entity.ReadmeDocument;
import com.autodoc.exception.ConflictException;
import com.autodoc.exception.ResourceNotFoundException;
import com.autodoc.repository.GenerationHistoryRepository;
import com.autodoc.repository.ProjectRepository;
import com.autodoc.repository.ReadmeRepository;
import com.autodoc.util.MarkdownExporter;
import com.autodoc.util.MarkdownValidator;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReadmeServiceImpl Unit Tests")
class ReadmeServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ReadmeRepository readmeRepository;

    @Mock
    private GenerationHistoryRepository generationHistoryRepository;

    @Mock
    private MarkdownValidator markdownValidator;

    @Mock
    private MarkdownExporter markdownExporter;

    @InjectMocks
    private ReadmeServiceImpl readmeService;

    private Project project;
    private ReadmeDocument readme;

    @BeforeEach
    void setUp() {
        project = new Project();
        project.setId(100L);
        project.setName("Demo");

        readme = new ReadmeDocument();
        readme.setId(10L);
        readme.setProject(project);
        readme.setTitle("Demo README");
        readme.setMarkdownContent("# Title\n\nBody");
        readme.setRenderedHtml("<h1>Title</h1>");
        readme.setVersionNumber(3);
        readme.setTemplateName("STANDARD");
        readme.setTone("FORMAL");
        readme.setUpdatedAt(Instant.parse("2026-04-14T10:00:00Z"));
    }

    @Test
    @DisplayName("Should return README by id")
    void getReadmeById_ShouldReturnResponse() {
        when(readmeRepository.findById(10L)).thenReturn(Optional.of(readme));

        ReadmeRetrieveResponse response = readmeService.getReadmeById(10L);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals(100L, response.getProjectId());
    }

    @Test
    @DisplayName("Should throw not found when README missing")
    void getReadmeById_ShouldThrowNotFound() {
        when(readmeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> readmeService.getReadmeById(99L));
    }

    @Test
    @DisplayName("Should reject update on ETag conflict")
    void updateReadme_ShouldThrowConflictOnEtagMismatch() {
        when(readmeRepository.findById(10L)).thenReturn(Optional.of(readme));

        ReadmeUpdateRequest request = new ReadmeUpdateRequest();
        request.setMarkdownContent("# Updated");
        request.setEtag("wrong-etag");

        assertThrows(ConflictException.class, () -> readmeService.updateReadme(10L, request));
        verify(readmeRepository, never()).save(any(ReadmeDocument.class));
    }

    @Test
    @DisplayName("Should update markdown when ETag matches")
    void updateReadme_ShouldUpdateWhenEtagMatches() {
        when(readmeRepository.findById(10L)).thenReturn(Optional.of(readme));
        when(markdownValidator.validate(any())).thenReturn(MarkdownValidator.ValidationResult.builder().isValid(true).build());
        when(markdownExporter.markdownToHtml(any())).thenReturn("<h1>Updated</h1>");
        when(readmeRepository.save(any(ReadmeDocument.class))).thenAnswer(inv -> inv.getArgument(0));

        String validEtag = java.util.Base64.getEncoder().encodeToString(
            (readme.getId() + ":" + readme.getVersionNumber() + ":" + readme.getUpdatedAt())
                .getBytes(java.nio.charset.StandardCharsets.UTF_8));

        ReadmeUpdateRequest request = new ReadmeUpdateRequest();
        request.setMarkdownContent("# Updated");
        request.setEtag(validEtag);

        ReadmeRetrieveResponse response = readmeService.updateReadme(10L, request);

        assertEquals("# Updated", response.getMarkdownContent());
        assertEquals(4, response.getVersionNumber());
    }

    @Test
    @DisplayName("Should download markdown format")
    void downloadReadme_ShouldReturnResourceForMarkdown() {
        when(readmeRepository.findById(10L)).thenReturn(Optional.of(readme));

        ReadmeDownloadRequest request = ReadmeDownloadRequest.builder()
            .format("md")
            .includeToc(false)
            .includeMetadata(false)
            .build();

        ByteArrayResource resource = (ByteArrayResource) readmeService.downloadReadme(10L, request);

        assertNotNull(resource);
        assertTrue(resource.contentLength() > 0);
    }

    @Test
    @DisplayName("Should throw on unsupported download format")
    void downloadReadme_ShouldThrowForUnsupportedFormat() {
        when(readmeRepository.findById(10L)).thenReturn(Optional.of(readme));

        ReadmeDownloadRequest request = ReadmeDownloadRequest.builder()
            .format("docx")
            .build();

        assertThrows(IllegalArgumentException.class, () -> readmeService.downloadReadme(10L, request));
    }

    @Test
    @DisplayName("Should return history page")
    void getHistory_ShouldReturnPage() {
        when(readmeRepository.findById(10L)).thenReturn(Optional.of(readme));
        when(generationHistoryRepository.findByReadmeDocument_IdAndDeletedAtIsNullOrderByStartedAtDesc(eq(10L), any()))
            .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        Page<?> page = readmeService.getHistory(10L, PageRequest.of(0, 10));

        assertEquals(0, page.getTotalElements());
    }

    @Test
    @DisplayName("Should soft delete README")
    void deleteReadme_ShouldSoftDelete() {
        when(readmeRepository.findById(10L)).thenReturn(Optional.of(readme));
        when(readmeRepository.save(any(ReadmeDocument.class))).thenAnswer(inv -> inv.getArgument(0));

        readmeService.deleteReadme(10L);

        verify(readmeRepository).save(any(ReadmeDocument.class));
        assertNotNull(readme.getDeletedAt());
        assertTrue(!readme.isCurrent());
    }
}
