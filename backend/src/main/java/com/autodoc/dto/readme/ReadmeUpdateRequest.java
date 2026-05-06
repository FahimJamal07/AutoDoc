package com.autodoc.dto.readme;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReadmeUpdateRequest {
    
    /**
     * Updated markdown content
     */
    @NotBlank(message = "Content cannot be blank")
    private String markdownContent;
    
    /**
     * ETag from previous read - used for optimistic locking/conflict detection
     * If the stored version has been modified, update will fail with 409 Conflict
     */
    private String etag;
    
    /**
     * Optional change description for version tracking
     */
    @Size(max = 200, message = "Change description cannot exceed 200 characters")
    private String changeDescription;
    
    /**
     * If true, doesn't regenerate rendered HTML (for bulk updates)
     * Default: false
     */
    private boolean skipHtmlGeneration = false;
}
