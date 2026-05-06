package com.autodoc.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "readme_documents")
public class ReadmeDocument extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @NotBlank
    @Size(max = 180)
    @Column(nullable = false, length = 180)
    private String title;

    @NotBlank
    @Lob
    @Column(name = "markdown_content", nullable = false, columnDefinition = "TEXT")
    private String markdownContent;

    @Lob
    @Column(name = "rendered_html", columnDefinition = "TEXT")
    private String renderedHtml;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber = 1;

    @Size(max = 80)
    @Column(name = "template_name", length = 80)
    private String templateName;

    @Size(max = 40)
    @Column(name = "tone", length = 40)
    private String tone;

    @Column(name = "is_current", nullable = false)
    private boolean isCurrent = true;

    @OneToMany(mappedBy = "readmeDocument", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GenerationHistory> generationHistory = new ArrayList<>();
}
