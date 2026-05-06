package com.autodoc.service;

import com.autodoc.dto.readme.ReadmeGenerationRequest;
import com.autodoc.dto.readme.ReadmeGenerationResponse;
import java.util.concurrent.CompletableFuture;

public interface ReadmeGenerationService {
    
    /**
     * Synchronously generate a README for a project.
     * Uses caching if available.
     *
     * @param request Generation request with project details
     * @return Generation response with README content
     */
    ReadmeGenerationResponse generateReadme(ReadmeGenerationRequest request);
    
    /**
     * Asynchronously generate a README for a project.
     * Useful for long-running generation operations.
     *
     * @param request Generation request
     * @return CompletableFuture with generation response
     */
    CompletableFuture<ReadmeGenerationResponse> generateReadmeAsync(ReadmeGenerationRequest request);
    
    /**
     * Generate a specific section of README.
     *
     * @param projectId Project ID
     * @param section Section name (e.g., "Installation", "Usage")
     * @param projectInfo Context about the project
     * @param language Programming language
     * @return Generated section content
     */
    String generateSection(String projectId, String section, String projectInfo, String language);
    
    /**
     * Validate if generated README is acceptable quality.
     *
     * @param readme Generated README content
     * @return true if quality is acceptable, false otherwise
     */
    boolean validateReadmeQuality(String readme);
    
    /**
     * Get cached README if available.
     *
     * @param projectId Project ID
     * @return Cached response or null if not found
     */
    ReadmeGenerationResponse getCachedReadme(Long projectId);
    
    /**
     * Clear cache for a specific project.
     *
     * @param projectId Project ID
     */
    void clearCache(Long projectId);
    
    /**
     * Clear all cached READMEs.
     */
    void clearAllCache();
}
