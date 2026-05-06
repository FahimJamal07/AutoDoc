package com.autodoc.dto.readme;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadmeSectionUpdate {
    
    /**
     * Section heading to match (e.g., "## Installation", "### Usage")
     */
    @NotBlank(message = "Section heading is required")
    private String sectionHeading;
    
    /**
     * New content for this section
     */
    @NotBlank(message = "Section content is required")
    private String sectionContent;
    
    /**
     * If true, insert new section instead of updating existing
     */
    private boolean insertIfMissing = false;
    
    /**
     * Position to insert if inserting (e.g., "after:## Installation")
     */
    private String insertPosition;
}
