package com.autodoc.service.impl;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.autodoc.dto.template.TemplateCreateRequest;
import com.autodoc.dto.template.TemplatePreviewRequest;
import com.autodoc.dto.template.TemplatePreviewResponse;
import com.autodoc.dto.template.TemplateResponse;
import com.autodoc.dto.template.TemplateUpdateRequest;
import com.autodoc.entity.ReadmeTemplate;
import com.autodoc.entity.User;
import com.autodoc.exception.ResourceNotFoundException;
import com.autodoc.exception.UnauthorizedProjectAccessException;
import com.autodoc.repository.ReadmeTemplateRepository;
import com.autodoc.repository.UserRepository;
import com.autodoc.service.TemplateService;

@Service
@Transactional(readOnly = true)
public class TemplateServiceImpl implements TemplateService {

    private final ReadmeTemplateRepository templateRepository;
    private final UserRepository userRepository;

    public TemplateServiceImpl(ReadmeTemplateRepository templateRepository, UserRepository userRepository) {
        this.templateRepository = templateRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<TemplateResponse> listVisible(Long userId) {
        return templateRepository.findVisibleTemplates(userId).stream().map(this::toResponse).toList();
    }

    @Override
    public TemplateResponse getById(Long id, Long userId) {
        ReadmeTemplate template = templateRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Template not found: " + id));
        checkOwnership(template, userId);
        return toResponse(template);
    }

    @Override
    public List<TemplateResponse> listVersions(Long id, Long userId) {
        ReadmeTemplate template = templateRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Template not found: " + id));
        checkOwnership(template, userId);
        return templateRepository.findActiveVersionsByTemplateKey(template.getTemplateKey())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional
    public TemplateResponse createCustom(TemplateCreateRequest request, Long userId) {
        User owner = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        int nextVersion = templateRepository.findMaxVersionByTemplateKey(request.templateKey()) + 1;

        ReadmeTemplate template = new ReadmeTemplate();
        template.setTemplateKey(normalizeKey(request.templateKey()));
        template.setName(request.name());
        template.setDescription(request.description());
        template.setBuiltIn(false);
        template.setVersionNumber(nextVersion);
        template.setDefaultTone(request.defaultTone());
        template.setSectionsJson(toSectionsJson(request.sections()));
        template.setTemplateMarkdown(request.templateMarkdown());
        template.setOwner(owner);

        return toResponse(templateRepository.save(template));
    }

    @Override
    @Transactional
    public TemplateResponse createNewVersion(Long id, TemplateUpdateRequest request, Long userId) {
        ReadmeTemplate current = templateRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Template not found: " + id));
        checkOwnership(current, userId);

        int nextVersion = templateRepository.findMaxVersionByTemplateKey(current.getTemplateKey()) + 1;

        ReadmeTemplate version = new ReadmeTemplate();
        version.setTemplateKey(current.getTemplateKey());
        version.setName(request.name());
        version.setDescription(request.description());
        version.setBuiltIn(current.isBuiltIn());
        version.setVersionNumber(nextVersion);
        version.setDefaultTone(request.defaultTone());
        version.setSectionsJson(toSectionsJson(request.sections()));
        version.setTemplateMarkdown(request.templateMarkdown());
        version.setOwner(current.getOwner());
        version.setActive(true);

        return toResponse(templateRepository.save(version));
    }

    @Override
    public TemplatePreviewResponse preview(TemplatePreviewRequest request, Long userId) {
        ReadmeTemplate template = templateRepository.findById(request.templateId())
            .orElseThrow(() -> new ResourceNotFoundException("Template not found: " + request.templateId()));
        checkOwnership(template, userId);

        List<String> sections = request.includedSections() == null || request.includedSections().isEmpty()
            ? parseSections(template.getSectionsJson())
            : request.includedSections();

        String markdown = template.getTemplateMarkdown();
        markdown = markdown.replace("{{projectName}}", fallback(request.projectName(), "My Project"));
        markdown = markdown.replace("{{projectDescription}}", fallback(request.projectDescription(), "A generated project README."));
        markdown = markdown.replace("{{language}}", fallback(request.language(), "TypeScript"));
        markdown = markdown.replace("{{tone}}", fallback(request.tone(), fallback(template.getDefaultTone(), "technical")));
        markdown = markdown.replace("{{generatedAt}}", Instant.now().toString());
        markdown = ensureSectionsPresent(markdown, sections);

        return new TemplatePreviewResponse(extractId(template), markdown, fallback(request.tone(), template.getDefaultTone()), sections);
    }

    private void checkOwnership(ReadmeTemplate template, Long userId) {
        Long ownerId = template.getOwner() == null ? null : extractId(template.getOwner());
        if (!template.isBuiltIn() && (ownerId == null || !ownerId.equals(userId))) {
            throw new UnauthorizedProjectAccessException("Not authorized to access template: " + extractId(template));
        }
    }

    private TemplateResponse toResponse(ReadmeTemplate t) {
        return new TemplateResponse(
            extractId(t),
            t.getTemplateKey(),
            t.getName(),
            t.getDescription(),
            t.isBuiltIn(),
            t.getVersionNumber(),
            t.getDefaultTone(),
            parseSections(t.getSectionsJson()),
            t.getTemplateMarkdown(),
            t.getOwner() != null ? extractId(t.getOwner()) : null,
            extractInstantField(t, "createdAt"),
            extractInstantField(t, "updatedAt")
        );
    }

    private String normalizeKey(String key) {
        return key.trim().toLowerCase().replace(' ', '-');
    }

    private String toSectionsJson(List<String> sections) {
        if (sections == null || sections.isEmpty()) {
            return "";
        }
        return String.join("\n", sections);
    }

    private List<String> parseSections(String sectionsJson) {
        if (sectionsJson == null || sectionsJson.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(sectionsJson.split("\\n"))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .toList();
    }

    private String fallback(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private Long extractId(Object entity) {
        try {
            Field idField = entity.getClass().getSuperclass().getDeclaredField("id");
            idField.setAccessible(true);
            Object value = idField.get(entity);
            return value instanceof Long ? (Long) value : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private Instant extractInstantField(Object entity, String fieldName) {
        try {
            Field field = entity.getClass().getSuperclass().getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(entity);
            return value instanceof Instant ? (Instant) value : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private String ensureSectionsPresent(String markdown, List<String> sections) {
        if (sections == null || sections.isEmpty()) {
            return markdown;
        }

        String result = markdown;
        for (String section : sections) {
            String heading = "## " + section;
            if (!result.contains(heading)) {
                result = result + "\n\n" + heading + "\nTODO: add content for " + section + ".";
            }
        }
        return result;
    }
}
