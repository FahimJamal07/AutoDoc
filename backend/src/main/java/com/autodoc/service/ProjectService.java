package com.autodoc.service;

import com.autodoc.dto.project.FileUploadResponse;
import com.autodoc.dto.project.ProjectCreateRequest;
import com.autodoc.dto.project.ProjectResponse;
import com.autodoc.dto.project.ProjectUpdateRequest;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface ProjectService {
    ProjectResponse create(ProjectCreateRequest request, Long userId);
    List<ProjectResponse> listByUser(Long userId);
    Page<ProjectResponse> listByUserPaginated(Long userId, Pageable pageable);
    ProjectResponse findById(Long id, Long userId);
    ProjectResponse update(Long id, ProjectUpdateRequest request, Long userId);
    void delete(Long id, Long userId);
    FileUploadResponse uploadFiles(Long projectId, MultipartFile file, Long userId);
    List<ProjectResponse> searchByName(String name, Long userId);
}
