package com.autodoc.dto.readme;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadmeDownloadRequest {
    
    /**
     * Format to download as
     */
    @NotBlank(message = "Format is required")
    private String format; // "md", "html", "pdf"
    
    /**
     * Whether to include table of contents
     */
    @Builder.Default
    private Boolean includeToc = true;
    
    /**
     * Whether to include metadata (generation info, etc.)
     */
    @Builder.Default
    private Boolean includeMetadata = false;
}
