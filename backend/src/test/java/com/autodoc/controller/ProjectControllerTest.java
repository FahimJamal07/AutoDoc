package com.autodoc.controller;

import com.autodoc.dto.project.FileUploadResponse;
import com.autodoc.dto.project.ProjectCreateRequest;
import com.autodoc.dto.project.ProjectResponse;
import com.autodoc.dto.project.ProjectUpdateRequest;
import com.autodoc.service.ProjectService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectController Unit Tests")
class ProjectControllerTest {

    @Mock
    private ProjectService projectService;

    @InjectMocks
    private ProjectController projectController;

    private ProjectResponse testProjectResponse;
    private Long testProjectId;

    @BeforeEach
    void setUp() {
        testProjectId = 100L;
        testProjectResponse = new ProjectResponse(
            testProjectId,
            "Test Project",
            "https://github.com/test/repo",
            "Java",
            42,
            Instant.now(),
            Instant.now()
        );
    }

    @Test
    @DisplayName("Should create project and return 201 Created")
    void testCreateProject() {
        ProjectCreateRequest request = new ProjectCreateRequest("New Project", "https://github.com/user/repo", "Python");
        
        when(projectService.create(eq(request), anyLong())).thenReturn(testProjectResponse);

        ResponseEntity<ProjectResponse> response = projectController.create(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Test Project", response.getBody().name());
        verify(projectService).create(eq(request), anyLong());
    }

    @Test
    @DisplayName("Should list paginated projects and return 200 OK")
    void testListPaginated() {
        Page<ProjectResponse> projectPage = new PageImpl<>(
            List.of(testProjectResponse),
            PageRequest.of(0, 10),
            1
        );
        
        when(projectService.listByUserPaginated(anyLong(), any())).thenReturn(projectPage);

        ResponseEntity<Page<ProjectResponse>> response = projectController.listPaginated(PageRequest.of(0, 10));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getTotalElements());
        assertEquals("Test Project", response.getBody().getContent().get(0).name());
    }

    @Test
    @DisplayName("Should find project by id and return 200 OK")
    void testFindById() {
        when(projectService.findById(eq(testProjectId), anyLong())).thenReturn(testProjectResponse);

        ResponseEntity<ProjectResponse> response = projectController.findById(testProjectId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Test Project", response.getBody().name());
        verify(projectService).findById(eq(testProjectId), anyLong());
    }

    @Test
    @DisplayName("Should update project and return 200 OK")
    void testUpdateProject() {
        ProjectUpdateRequest updateRequest = new ProjectUpdateRequest("Updated", "https://github.com/updated/repo", "Go", "Updated description");
        
        when(projectService.update(eq(testProjectId), eq(updateRequest), anyLong())).thenReturn(testProjectResponse);

        ResponseEntity<ProjectResponse> response = projectController.update(testProjectId, updateRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(projectService).update(eq(testProjectId), eq(updateRequest), anyLong());
    }

    @Test
    @DisplayName("Should delete project and return 204 No Content")
    void testDeleteProject() {
        ResponseEntity<Void> response = projectController.delete(testProjectId);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(projectService).delete(eq(testProjectId), anyLong());
    }

    @Test
    @DisplayName("Should upload files and return 202 Accepted")
    void testUploadFiles() {
        MultipartFile mockFile = mock(MultipartFile.class);
        FileUploadResponse uploadResponse = new FileUploadResponse(testProjectId, 42, "Java", "Files uploaded successfully");
        
        when(projectService.uploadFiles(eq(testProjectId), eq(mockFile), anyLong())).thenReturn(uploadResponse);

        ResponseEntity<FileUploadResponse> response = projectController.uploadFiles(testProjectId, mockFile);

        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(42, response.getBody().filesExtracted());
        assertEquals("Java", response.getBody().primaryLanguageDetected());
        verify(projectService).uploadFiles(eq(testProjectId), eq(mockFile), anyLong());
    }
}
