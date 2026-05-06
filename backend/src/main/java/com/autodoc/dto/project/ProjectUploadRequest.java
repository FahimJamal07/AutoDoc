package com.autodoc.dto.project;

import org.springframework.web.multipart.MultipartFile;

public record ProjectUploadRequest(
    Long projectId,
    MultipartFile file
) {
}
