package com.autodoc.service.impl;

import com.autodoc.dto.project.FileUploadResponse;
import com.autodoc.dto.project.ProjectCreateRequest;
import com.autodoc.dto.project.ProjectResponse;
import com.autodoc.dto.project.ProjectUpdateRequest;
import com.autodoc.entity.Project;
import com.autodoc.entity.User;
import com.autodoc.exception.FileProcessingException;
import com.autodoc.exception.ResourceNotFoundException;
import com.autodoc.exception.UnauthorizedProjectAccessException;
import com.autodoc.repository.ProjectRepository;
import com.autodoc.repository.UserRepository;
import com.autodoc.service.ProjectService;
import com.autodoc.util.ZipFileUtil;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final FileParsingServiceImpl fileParsingService;
    private final ZipFileUtil zipFileUtil;

    @Override
    @Transactional
    public ProjectResponse create(ProjectCreateRequest request, Long userId) {
        User owner = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        Project project = new Project();
        project.setName(request.name());
        project.setRepoUrl(request.repoUrl());
        project.setPrimaryLanguage(request.primaryLanguage());
        project.setOwner(owner);
        project = projectRepository.save(project);

        log.info("Created project {} for user {}", project.getId(), userId);
        return toResponse(project);
    }

    @Override
    public List<ProjectResponse> listByUser(Long userId) {
        return projectRepository.findByOwner_IdAndDeletedAtIsNull(userId).stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    public Page<ProjectResponse> listByUserPaginated(Long userId, Pageable pageable) {
        return projectRepository.findByOwner_IdAndDeletedAtIsNullOrderByUpdatedAtDesc(userId, pageable)
            .map(this::toResponse);
    }

    @Override
    public ProjectResponse findById(Long id, Long userId) {
        Project project = projectRepository.findByIdActive(id)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));

        if (!project.getOwner().getId().equals(userId)) {
            throw new UnauthorizedProjectAccessException("Not authorized to access project: " + id);
        }

        return toResponse(project);
    }

    @Override
    @Transactional
    public ProjectResponse update(Long id, ProjectUpdateRequest request, Long userId) {
        Project project = projectRepository.findByIdActive(id)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));

        if (!project.getOwner().getId().equals(userId)) {
            throw new UnauthorizedProjectAccessException("Not authorized to update project: " + id);
        }

        project.setName(request.name());
        project.setRepoUrl(request.repoUrl());
        project.setPrimaryLanguage(request.primaryLanguage());
        project.setDescription(request.description());
        project = projectRepository.save(project);

        log.info("Updated project {} for user {}", id, userId);
        return toResponse(project);
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        Project project = projectRepository.findByIdActive(id)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));

        if (!project.getOwner().getId().equals(userId)) {
            throw new UnauthorizedProjectAccessException("Not authorized to delete project: " + id);
        }

        project.setDeletedAt(Instant.now());
        projectRepository.save(project);

        log.info("Deleted project {} for user {}", id, userId);
    }

    @Override
    @Transactional
    public FileUploadResponse uploadFiles(Long projectId, MultipartFile file, Long userId) {
        Project project = projectRepository.findByIdActive(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));

        if (!project.getOwner().getId().equals(userId)) {
            throw new UnauthorizedProjectAccessException("Not authorized to upload files to project: " + projectId);
        }

        fileParsingService.validateFile(file);

        try {
            byte[] fileBytes = file.getBytes();

            int fileCount = fileParsingService.countFiles(fileBytes);
            project.setFileCount(fileCount);

            String language = zipFileUtil.detectPrimaryLanguage(fileBytes);
            if (language != null) {
                project.setPrimaryLanguage(language);
            }

            project.setLastScannedAt(Instant.now());
            projectRepository.save(project);

            log.info("Uploaded {} files to project {} for user {}", fileCount, projectId, userId);
            return new FileUploadResponse(projectId, fileCount, language, "Files uploaded and processed successfully");

        } catch (IOException e) {
            throw new FileProcessingException("Failed to process uploaded file", e);
        }
    }

    @Override
    public List<ProjectResponse> searchByName(String name, Long userId) {
        return projectRepository.findByOwner_IdAndDeletedAtIsNull(userId).stream()
            .filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()))
            .map(this::toResponse)
            .toList();
    }

    private ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
            project.getId(),
            project.getName(),
            project.getRepoUrl(),
            project.getPrimaryLanguage(),
            project.getFileCount(),
            project.getCreatedAt(),
            project.getUpdatedAt()
        );
    }
}
