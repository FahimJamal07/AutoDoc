package com.autodoc.service.impl;

import com.autodoc.dto.project.FileUploadResponse;
import com.autodoc.dto.project.ProjectCreateRequest;
import com.autodoc.dto.project.ProjectResponse;
import com.autodoc.dto.project.ProjectUpdateRequest;
import com.autodoc.entity.Project;
import com.autodoc.entity.User;
import com.autodoc.exception.FileSizeExceededException;
import com.autodoc.exception.ResourceNotFoundException;
import com.autodoc.exception.UnauthorizedProjectAccessException;
import com.autodoc.repository.ProjectRepository;
import com.autodoc.repository.UserRepository;
import com.autodoc.util.ZipFileUtil;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectService Unit Tests")
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FileParsingServiceImpl fileParsingService;

    @Mock
    private ZipFileUtil zipFileUtil;

    @InjectMocks
    private ProjectServiceImpl projectService;

    private User testUser;
    private Project testProject;
    private Long testUserId;
    private Long testProjectId;

    @BeforeEach
    void setUp() {
        testUserId = 1L;
        testProjectId = 100L;

        testUser = new User();
        testUser.setId(testUserId);
        testUser.setEmail("user@example.com");
        testUser.setDisplayName("Test User");

        testProject = new Project();
        testProject.setId(testProjectId);
        testProject.setName("Test Project");
        testProject.setOwner(testUser);
        testProject.setRepoUrl("https://github.com/test/repo");
        testProject.setPrimaryLanguage("Java");
        testProject.setFileCount(0);
        testProject.setCreatedAt(Instant.now());
        testProject.setUpdatedAt(Instant.now());
    }

    @Test
    @DisplayName("Should create project successfully")
    void testCreateProject() {
        ProjectCreateRequest request = new ProjectCreateRequest("New Project", "https://github.com/user/repo", "Python");
        
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);

        ProjectResponse response = projectService.create(request, testUserId);

        assertNotNull(response);
        assertEquals("Test Project", response.name());
        assertEquals("Java", response.primaryLanguage());
        verify(userRepository).findById(testUserId);
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user not found during create")
    void testCreateProject_UserNotFound() {
        ProjectCreateRequest request = new ProjectCreateRequest("New Project", "https://github.com/user/repo", "Python");
        
        when(userRepository.findById(testUserId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> projectService.create(request, testUserId));
        verify(projectRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should list all active projects for user")
    void testListByUser() {
        List<Project> projects = List.of(testProject);
        
        when(projectRepository.findByOwner_IdAndDeletedAtIsNull(testUserId)).thenReturn(projects);

        List<ProjectResponse> responses = projectService.listByUser(testUserId);

        assertEquals(1, responses.size());
        assertEquals("Test Project", responses.get(0).name());
        verify(projectRepository).findByOwner_IdAndDeletedAtIsNull(testUserId);
    }

    @Test
    @DisplayName("Should return paginated projects for user")
    void testListByUserPaginated() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Project> projectPage = new PageImpl<>(List.of(testProject), pageable, 1);
        
        when(projectRepository.findByOwner_IdAndDeletedAtIsNullOrderByUpdatedAtDesc(testUserId, pageable))
            .thenReturn(projectPage);

        Page<ProjectResponse> responses = projectService.listByUserPaginated(testUserId, pageable);

        assertEquals(1, responses.getTotalElements());
        assertEquals("Test Project", responses.getContent().get(0).name());
        verify(projectRepository).findByOwner_IdAndDeletedAtIsNullOrderByUpdatedAtDesc(testUserId, pageable);
    }

    @Test
    @DisplayName("Should find project by id with authorization check")
    void testFindById_Success() {
        when(projectRepository.findByIdActive(testProjectId)).thenReturn(Optional.of(testProject));

        ProjectResponse response = projectService.findById(testProjectId, testUserId);

        assertNotNull(response);
        assertEquals("Test Project", response.name());
        verify(projectRepository).findByIdActive(testProjectId);
    }

    @Test
    @DisplayName("Should throw unauthorized exception when accessing other user's project")
    void testFindById_UnauthorizedAccess() {
        when(projectRepository.findByIdActive(testProjectId)).thenReturn(Optional.of(testProject));

        Long otherUserId = 999L;
        assertThrows(UnauthorizedProjectAccessException.class, () -> projectService.findById(testProjectId, otherUserId));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when project not found")
    void testFindById_NotFound() {
        when(projectRepository.findByIdActive(testProjectId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> projectService.findById(testProjectId, testUserId));
    }

    @Test
    @DisplayName("Should update project successfully")
    void testUpdateProject() {
        ProjectUpdateRequest request = new ProjectUpdateRequest("Updated Name", "https://github.com/updated/repo", "Go", "Updated description");
        
        when(projectRepository.findByIdActive(testProjectId)).thenReturn(Optional.of(testProject));
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);

        ProjectResponse response = projectService.update(testProjectId, request, testUserId);

        assertNotNull(response);
        verify(projectRepository).findByIdActive(testProjectId);
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    @DisplayName("Should throw UnauthorizedProjectAccessException when updating other user's project")
    void testUpdateProject_UnauthorizedAccess() {
        ProjectUpdateRequest request = new ProjectUpdateRequest("Updated", "https://github.com/updated/repo", "Go", "desc");
        
        when(projectRepository.findByIdActive(testProjectId)).thenReturn(Optional.of(testProject));

        Long otherUserId = 999L;
        assertThrows(UnauthorizedProjectAccessException.class, () -> projectService.update(testProjectId, request, otherUserId));
        verify(projectRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should delete project with soft delete")
    void testDeleteProject() {
        when(projectRepository.findByIdActive(testProjectId)).thenReturn(Optional.of(testProject));
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);

        projectService.delete(testProjectId, testUserId);

        verify(projectRepository).findByIdActive(testProjectId);
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    @DisplayName("Should throw UnauthorizedProjectAccessException when deleting other user's project")
    void testDeleteProject_UnauthorizedAccess() {
        when(projectRepository.findByIdActive(testProjectId)).thenReturn(Optional.of(testProject));

        Long otherUserId = 999L;
        assertThrows(UnauthorizedProjectAccessException.class, () -> projectService.delete(testProjectId, otherUserId));
        verify(projectRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should upload files and detect language")
    void testUploadFiles_Success() throws Exception {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.getBytes()).thenReturn("test data".getBytes());
        
        when(projectRepository.findByIdActive(testProjectId)).thenReturn(Optional.of(testProject));
        doNothing().when(fileParsingService).validateFile(mockFile);
        when(fileParsingService.countFiles(any(byte[].class))).thenReturn(42);
        when(zipFileUtil.detectPrimaryLanguage(any(byte[].class))).thenReturn("Java");
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);

        FileUploadResponse response = projectService.uploadFiles(testProjectId, mockFile, testUserId);

        assertNotNull(response);
        assertEquals(testProjectId, response.projectId());
        assertEquals(42, response.filesExtracted());
        assertEquals("Java", response.primaryLanguageDetected());
        verify(fileParsingService).validateFile(mockFile);
        verify(fileParsingService).countFiles(any(byte[].class));
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    @DisplayName("Should throw UnauthorizedProjectAccessException when uploading to other user's project")
    void testUploadFiles_UnauthorizedAccess() throws Exception {
        MultipartFile mockFile = mock(MultipartFile.class);
        
        when(projectRepository.findByIdActive(testProjectId)).thenReturn(Optional.of(testProject));

        Long otherUserId = 999L;
        assertThrows(UnauthorizedProjectAccessException.class, 
            () -> projectService.uploadFiles(testProjectId, mockFile, otherUserId));
        verify(fileParsingService, never()).validateFile(any());
    }

    @Test
    @DisplayName("Should throw FileSizeExceededException during upload")
    void testUploadFiles_FileSizeExceeded() throws Exception {
        MultipartFile mockFile = mock(MultipartFile.class);
        
        when(projectRepository.findByIdActive(testProjectId)).thenReturn(Optional.of(testProject));
        doThrow(new FileSizeExceededException("File too large")).when(fileParsingService).validateFile(mockFile);

        assertThrows(FileSizeExceededException.class, 
            () -> projectService.uploadFiles(testProjectId, mockFile, testUserId));
        verify(projectRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should search projects by name")
    void testSearchByName() {
        List<Project> projects = List.of(testProject);
        
        when(projectRepository.findByOwner_IdAndDeletedAtIsNull(testUserId)).thenReturn(projects);

        List<ProjectResponse> responses = projectService.searchByName("Test", testUserId);

        assertEquals(1, responses.size());
        assertEquals("Test Project", responses.get(0).name());
    }

    @Test
    @DisplayName("Should return empty list when no projects match search")
    void testSearchByName_NoMatch() {
        List<Project> projects = List.of(testProject);
        
        when(projectRepository.findByOwner_IdAndDeletedAtIsNull(testUserId)).thenReturn(projects);

        List<ProjectResponse> responses = projectService.searchByName("NonExistent", testUserId);

        assertTrue(responses.isEmpty());
    }

    @Test
    @DisplayName("Should perform case-insensitive search")
    void testSearchByName_CaseInsensitive() {
        List<Project> projects = List.of(testProject);
        
        when(projectRepository.findByOwner_IdAndDeletedAtIsNull(testUserId)).thenReturn(projects);

        List<ProjectResponse> responses = projectService.searchByName("test project", testUserId);

        assertEquals(1, responses.size());
        assertEquals("Test Project", responses.get(0).name());
    }
}
