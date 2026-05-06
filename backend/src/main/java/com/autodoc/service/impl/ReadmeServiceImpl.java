package com.autodoc.service.impl;

import com.autodoc.dto.readme.ReadmeDownloadRequest;
import com.autodoc.dto.readme.ReadmeHistoryEntry;
import com.autodoc.dto.readme.ReadmePreviewResponse;
import com.autodoc.dto.readme.ReadmeRetrieveResponse;
import com.autodoc.dto.readme.ReadmeSectionUpdate;
import com.autodoc.dto.readme.ReadmeUpdateRequest;
import com.autodoc.entity.GenerationHistory;
import com.autodoc.entity.Project;
import com.autodoc.entity.ReadmeDocument;
import com.autodoc.exception.ConflictException;
import com.autodoc.exception.ResourceNotFoundException;
import com.autodoc.repository.GenerationHistoryRepository;
import com.autodoc.repository.ProjectRepository;
import com.autodoc.repository.ReadmeRepository;
import com.autodoc.service.ReadmeService;
import com.autodoc.util.MarkdownExporter;
import com.autodoc.util.MarkdownValidator;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReadmeServiceImpl implements ReadmeService {

    private final ProjectRepository projectRepository;
    private final ReadmeRepository readmeRepository;
    private final GenerationHistoryRepository generationHistoryRepository;
    private final MarkdownValidator markdownValidator;
    private final MarkdownExporter markdownExporter;

    @Override
    public ReadmeRetrieveResponse getReadmeById(Long readmeId) {
        ReadmeDocument readme = getActiveReadme(readmeId);
        return toResponse(readme);
    }

    @Override
    public ReadmeRetrieveResponse getCurrentReadmeByProject(Long projectId) {
        ReadmeDocument readme = readmeRepository.findCurrentByProjectId(projectId);
        if (readme == null || readme.getDeletedAt() != null) {
            return null;
        }
        return toResponse(readme);
    }

    @Override
    @Transactional
    public ReadmeRetrieveResponse createReadme(Long projectId, String title, String content, String template, String tone) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));

        MarkdownValidator.ValidationResult validation = markdownValidator.validate(content);
        if (!validation.isValid()) {
            log.warn("Creating README with markdown warnings/errors for project {}: {}", projectId, validation.getErrors());
        }

        List<ReadmeDocument> existing = readmeRepository.findByProject_IdAndDeletedAtIsNull(projectId);
        for (ReadmeDocument item : existing) {
            if (item.isCurrent()) {
                item.setCurrent(false);
            }
        }

        ReadmeDocument readme = new ReadmeDocument();
        readme.setProject(project);
        readme.setTitle(title);
        readme.setMarkdownContent(content);
        readme.setRenderedHtml(markdownExporter.markdownToHtml(content));
        readme.setTemplateName(template);
        readme.setTone(tone);
        readme.setVersionNumber(nextVersion(existing));
        readme.setCurrent(true);

        ReadmeDocument saved = readmeRepository.save(readme);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ReadmeRetrieveResponse updateReadme(Long readmeId, ReadmeUpdateRequest request) {
        ReadmeDocument readme = getActiveReadme(readmeId);

        if (request.getEtag() != null && !request.getEtag().equals(generateEtag(readme))) {
            throw new ConflictException("README has been modified. Please refresh and retry.");
        }

        MarkdownValidator.ValidationResult validation = markdownValidator.validate(request.getMarkdownContent());
        if (!validation.isValid()) {
            log.warn("Updating README {} with markdown warnings/errors: {}", readmeId, validation.getErrors());
        }

        readme.setMarkdownContent(request.getMarkdownContent());
        if (!request.isSkipHtmlGeneration()) {
            readme.setRenderedHtml(markdownExporter.markdownToHtml(request.getMarkdownContent()));
        }
        readme.setVersionNumber(readme.getVersionNumber() + 1);

        return toResponse(readmeRepository.save(readme));
    }

    @Override
    @Transactional
    public ReadmeRetrieveResponse updateSection(Long readmeId, ReadmeSectionUpdate sectionUpdate) {
        ReadmeDocument readme = getActiveReadme(readmeId);

        String updated = updateSectionInContent(
            readme.getMarkdownContent(),
            sectionUpdate.getSectionHeading(),
            sectionUpdate.getSectionContent(),
            sectionUpdate.isInsertIfMissing(),
            sectionUpdate.getInsertPosition()
        );

        readme.setMarkdownContent(updated);
        readme.setRenderedHtml(markdownExporter.markdownToHtml(updated));
        readme.setVersionNumber(readme.getVersionNumber() + 1);

        return toResponse(readmeRepository.save(readme));
    }

    @Override
    public ReadmePreviewResponse getPreview(Long readmeId) {
        ReadmeDocument readme = getActiveReadme(readmeId);

        MarkdownValidator.MarkdownStructure structure = markdownValidator.extractStructure(readme.getMarkdownContent());
        List<ReadmePreviewResponse.TableOfContentsEntry> toc = markdownValidator.extractTableOfContents(readme.getMarkdownContent())
            .stream()
            .map(entry -> ReadmePreviewResponse.TableOfContentsEntry.builder()
                .level(String.valueOf(entry.getLevel()))
                .text(entry.getText())
                .anchor(entry.getAnchor())
                .build())
            .toList();

        String html = readme.getRenderedHtml() != null
            ? readme.getRenderedHtml()
            : markdownExporter.markdownToHtml(readme.getMarkdownContent());

        return ReadmePreviewResponse.builder()
            .readmeId(readme.getId())
            .projectId(readme.getProject().getId())
            .title(readme.getTitle())
            .htmlContent(html)
            .tableOfContents(toc)
            .estimatedReadTimeMinutes(markdownValidator.estimateReadTimeMinutes(readme.getMarkdownContent()))
            .wordCount(markdownValidator.getWordCount(readme.getMarkdownContent()))
            .codeBlocksInfo(ReadmePreviewResponse.CodeBlocksInfo.builder()
                .totalCount(structure.getCodeBlocksByLanguage().values().stream().mapToInt(Integer::intValue).sum())
                .byLanguage(structure.getCodeBlocksByLanguage())
                .build())
            .build();
    }

    @Override
    public Page<ReadmeHistoryEntry> getHistory(Long readmeId, Pageable pageable) {
        getActiveReadme(readmeId);
        return generationHistoryRepository
            .findByReadmeDocument_IdAndDeletedAtIsNullOrderByStartedAtDesc(readmeId, pageable)
            .map(this::toHistoryEntry);
    }

    @Override
    public Resource downloadReadme(Long readmeId, ReadmeDownloadRequest request) {
        ReadmeDocument readme = getActiveReadme(readmeId);

        String format = request.getFormat().toLowerCase();
        boolean includeToc = Boolean.TRUE.equals(request.getIncludeToc());
        boolean includeMetadata = Boolean.TRUE.equals(request.getIncludeMetadata());

        String markdown = includeToc
            ? markdownValidator.prependTableOfContents(readme.getMarkdownContent())
            : readme.getMarkdownContent();

        String output;
        if ("md".equals(format)) {
            output = withMetadata(readme, markdown, includeMetadata);
        } else if ("html".equals(format)) {
            output = markdownExporter.markdownToHtml(withMetadata(readme, markdown, includeMetadata));
        } else if ("pdf".equals(format)) {
            // Placeholder implementation: provide HTML payload until PDF engine is integrated.
            output = markdownExporter.markdownToHtml(withMetadata(readme, markdown, includeMetadata));
        } else {
            throw new IllegalArgumentException("Unsupported format: " + format);
        }

        return new ByteArrayResource(output.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    @Transactional
    public void deleteReadme(Long readmeId) {
        ReadmeDocument readme = getActiveReadme(readmeId);
        readme.setDeletedAt(Instant.now());
        readme.setCurrent(false);
        readmeRepository.save(readme);
    }

    @Override
    public List<ReadmeRetrieveResponse> getVersionHistory(Long readmeId) {
        ReadmeDocument readme = getActiveReadme(readmeId);
        return readmeRepository
            .findByProject_IdAndDeletedAtIsNullOrderByVersionNumberDesc(readme.getProject().getId())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional
    public ReadmeRetrieveResponse revertToVersion(Long readmeId, Integer versionNumber) {
        ReadmeDocument current = getActiveReadme(readmeId);
        ReadmeDocument target = readmeRepository
            .findByProject_IdAndDeletedAtIsNullOrderByVersionNumberDesc(current.getProject().getId())
            .stream()
            .filter(item -> versionNumber.equals(item.getVersionNumber()))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("Version not found: " + versionNumber));

        current.setMarkdownContent(target.getMarkdownContent());
        current.setRenderedHtml(markdownExporter.markdownToHtml(target.getMarkdownContent()));
        current.setVersionNumber(current.getVersionNumber() + 1);

        return toResponse(readmeRepository.save(current));
    }

    @Override
    public MarkdownValidator.ValidationResult validateMarkdown(String content) {
        return markdownValidator.validate(content);
    }

    @Override
    public Page<ReadmeRetrieveResponse> search(String query, Pageable pageable) {
        return readmeRepository.search(query, pageable).map(this::toResponse);
    }

    private ReadmeDocument getActiveReadme(Long readmeId) {
        ReadmeDocument readme = readmeRepository.findById(readmeId)
            .orElseThrow(() -> new ResourceNotFoundException("README not found: " + readmeId));
        if (readme.getDeletedAt() != null) {
            throw new ResourceNotFoundException("README not found: " + readmeId);
        }
        return readme;
    }

    private int nextVersion(List<ReadmeDocument> existing) {
        return existing.stream().map(ReadmeDocument::getVersionNumber).max(Integer::compareTo).orElse(0) + 1;
    }

    private ReadmeRetrieveResponse toResponse(ReadmeDocument readme) {
        List<String> sections = new ArrayList<>();
        MarkdownValidator.MarkdownStructure structure = markdownValidator.extractStructure(readme.getMarkdownContent());
        if (structure != null && structure.getHeadings() != null) {
            for (MarkdownValidator.MarkdownStructure.HeadingEntry heading : structure.getHeadings()) {
                sections.add(heading.text);
            }
        }

        return ReadmeRetrieveResponse.builder()
            .id(readme.getId())
            .projectId(readme.getProject().getId())
            .title(readme.getTitle())
            .markdownContent(readme.getMarkdownContent())
            .renderedHtml(readme.getRenderedHtml())
            .versionNumber(readme.getVersionNumber())
            .templateName(readme.getTemplateName())
            .tone(readme.getTone())
            .sections(sections)
            .updatedAt(readme.getUpdatedAt())
            .etag(generateEtag(readme))
            .build();
    }

    private ReadmeHistoryEntry toHistoryEntry(GenerationHistory history) {
        Long generationTimeMs = null;
        if (history.getStartedAt() != null && history.getCompletedAt() != null) {
            generationTimeMs = history.getCompletedAt().toEpochMilli() - history.getStartedAt().toEpochMilli();
        }

        int tokenCount = (history.getTokensInput() == null ? 0 : history.getTokensInput())
            + (history.getTokensOutput() == null ? 0 : history.getTokensOutput());

        return ReadmeHistoryEntry.builder()
            .historyId(history.getId())
            .readmeVersion(history.getReadmeDocument() != null ? history.getReadmeDocument().getVersionNumber() : null)
            .status(history.getStatus() != null ? history.getStatus().name() : null)
            .model(history.getModelName())
            .template(null)
            .tone(null)
            .generatedAt(history.getStartedAt())
            .tokensUsed(tokenCount)
            .generationTimeMs(generationTimeMs)
            .errorMessage(history.getErrorMessage())
            .build();
    }

    private String generateEtag(ReadmeDocument readme) {
        String payload = readme.getId() + ":" + readme.getVersionNumber() + ":" + readme.getUpdatedAt();
        return Base64.getEncoder().encodeToString(payload.getBytes(StandardCharsets.UTF_8));
    }

    private String withMetadata(ReadmeDocument readme, String markdown, boolean includeMetadata) {
        if (!includeMetadata) {
            return markdown;
        }

        return "<!-- Title: " + readme.getTitle() + " -->\n"
            + "<!-- Version: " + readme.getVersionNumber() + " -->\n"
            + "<!-- ExportedAt: " + Instant.now() + " -->\n\n"
            + markdown;
    }

    private String updateSectionInContent(String content, String sectionHeading, String newContent,
                                          boolean insertIfMissing, String insertPosition) {
        Pattern sectionPattern = Pattern.compile(
            "^" + Pattern.quote(sectionHeading) + "\\s*$.*?(?=^#{1,6}\\s|\\Z)",
            Pattern.MULTILINE | Pattern.DOTALL
        );

        Matcher matcher = sectionPattern.matcher(content);
        if (matcher.find()) {
            return matcher.replaceFirst(sectionHeading + "\n\n" + newContent + "\n\n");
        }

        if (!insertIfMissing) {
            return content;
        }

        if (insertPosition != null && insertPosition.startsWith("after:")) {
            String afterHeading = insertPosition.substring(6);
            Pattern afterPattern = Pattern.compile("^" + Pattern.quote(afterHeading) + ".*?$", Pattern.MULTILINE);
            Matcher afterMatcher = afterPattern.matcher(content);
            if (afterMatcher.find()) {
                int insertAt = afterMatcher.end();
                return content.substring(0, insertAt)
                    + "\n\n" + sectionHeading + "\n\n" + newContent
                    + content.substring(insertAt);
            }
        }

        return content + "\n\n" + sectionHeading + "\n\n" + newContent;
    }
}
