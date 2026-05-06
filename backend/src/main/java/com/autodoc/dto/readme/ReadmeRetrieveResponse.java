package com.autodoc.dto.readme;

import java.time.Instant;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReadmeRetrieveResponse {
    
    /**
     * README document ID
     */
    private Long id;
    
    /**
     * Project ID
     */
    private Long projectId;
    
    /**
     * README title
     */
    private String title;
    
    /**
     * Full markdown content
     */
    private String markdownContent;
    
    /**
     * Rendered HTML version (cached)
     */
    private String renderedHtml;
    
    /**
     * Current version number
     */
    private Integer versionNumber;
    
    /**
     * Template used for generation
     */
    private String templateName;
    
    /**
     * Writing tone used
     */
    private String tone;
    
    /**
     * List of sections in README
     */
    private java.util.List<String> sections;
    
    /**
     * When this README was created/updated
     */
    private Instant updatedAt;
    
    /**
     * ETag for optimistic locking (conflict detection)
     */
    private String etag;
}
