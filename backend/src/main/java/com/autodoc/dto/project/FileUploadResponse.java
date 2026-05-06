package com.autodoc.dto.project;

public record FileUploadResponse(
    Long projectId,
    int filesExtracted,
    String primaryLanguageDetected,
    String message
) {
}
