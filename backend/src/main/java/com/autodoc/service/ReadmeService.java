package com.autodoc.service;

import com.autodoc.dto.readme.ReadmeDownloadRequest;
import com.autodoc.dto.readme.ReadmeHistoryEntry;
import com.autodoc.dto.readme.ReadmePreviewResponse;
import com.autodoc.dto.readme.ReadmeRetrieveResponse;
import com.autodoc.dto.readme.ReadmeSectionUpdate;
import com.autodoc.dto.readme.ReadmeUpdateRequest;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReadmeService {
    
    /**
     * Retrieve a README by ID
     */
    ReadmeRetrieveResponse getReadmeById(Long readmeId);
    
    /**
     * Get the current README for a project
     */
    ReadmeRetrieveResponse getCurrentReadmeByProject(Long projectId);
    
    /**
     * Create a new README (usually from generation service)
     */
    ReadmeRetrieveResponse createReadme(Long projectId, String title, String content, 
                                       String template, String tone);
    
    /**
     * Update README content with optimistic locking via ETags
     */
    ReadmeRetrieveResponse updateReadme(Long readmeId, ReadmeUpdateRequest request);
    
    /**
     * Update a specific section of README
     */
    ReadmeRetrieveResponse updateSection(Long readmeId, ReadmeSectionUpdate sectionUpdate);
    
    /**
     * Get preview data for README (with HTML rendering, TOC, stats)
     */
    ReadmePreviewResponse getPreview(Long readmeId);
    
    /**
     * Get generation history for a README
     */
    Page<ReadmeHistoryEntry> getHistory(Long readmeId, Pageable pageable);
    
    /**
     * Download README in specified format
     */
    Resource downloadReadme(Long readmeId, ReadmeDownloadRequest request);
    
    /**
     * Delete a README
     */
    void deleteReadme(Long readmeId);
    
    /**
     * Get version history of a README
     */
    List<ReadmeRetrieveResponse> getVersionHistory(Long readmeId);
    
    /**
     * Revert to a specific version
     */
    ReadmeRetrieveResponse revertToVersion(Long readmeId, Integer versionNumber);
    
    /**
     * Validate markdown content
     */
    com.autodoc.util.MarkdownValidator.ValidationResult validateMarkdown(String content);
    
    /**
     * Search READMEs by content or title
     */
    Page<ReadmeRetrieveResponse> search(String query, Pageable pageable);
}
