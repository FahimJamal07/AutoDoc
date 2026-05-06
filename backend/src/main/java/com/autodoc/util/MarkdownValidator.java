package com.autodoc.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MarkdownValidator {

    private static final Pattern HEADING_PATTERN = Pattern.compile("^(#{1,6})\\s+(.+)$", Pattern.MULTILINE);
    private static final Pattern CODE_BLOCK_PATTERN = Pattern.compile("```([a-zA-Z0-9]*)", Pattern.MULTILINE);
    private static final Pattern LINK_PATTERN = Pattern.compile("\\[([^\\]]+)\\]\\(([^)]+)\\)");
    private static final Pattern IMAGE_PATTERN = Pattern.compile("!\\[([^\\]]*)\\]\\(([^)]+)\\)");
    private static final Pattern LIST_PATTERN = Pattern.compile("^\\s*[-*+]\\s+", Pattern.MULTILINE);
    private static final Pattern ORDERED_LIST_PATTERN = Pattern.compile("^\\s*\\d+\\.\\s+", Pattern.MULTILINE);

    /**
     * Validate markdown content
     */
    public ValidationResult validate(String markdown) {
        if (markdown == null || markdown.isEmpty()) {
            return ValidationResult.builder()
                .isValid(false)
                .addError("Content cannot be empty")
                .build();
        }

        ValidationResult result = ValidationResult.builder().isValid(true).build();

        // Check minimum length
        if (markdown.length() < 100) {
            result.addWarning("Content is very short (< 100 characters)");
        }

        // Check maximum length
        if (markdown.length() > 1000000) {
            result.addError("Content exceeds maximum length (1MB)");
            result.setIsValid(false);
            return result;
        }

        // Check for proper markdown structure
        if (!hasValidStructure(markdown)) {
            result.addError("Invalid markdown structure - missing headings");
            result.setIsValid(false);
        }

        // Validate code blocks
        validateCodeBlocks(markdown, result);

        // Validate links
        validateLinks(markdown, result);

        // Check for common issues
        checkCommonIssues(markdown, result);

        log.debug("Markdown validation: valid={}, errors={}, warnings={}", 
            result.isValid, result.errors.size(), result.warnings.size());

        return result;
    }

    /**
     * Extract structure from markdown (headings, lists, code blocks)
     */
    public MarkdownStructure extractStructure(String markdown) {
        MarkdownStructure structure = new MarkdownStructure();

        // Extract headings
        Matcher headingMatcher = HEADING_PATTERN.matcher(markdown);
        while (headingMatcher.find()) {
            int level = headingMatcher.group(1).length();
            String text = headingMatcher.group(2);
            structure.addHeading(level, text);
        }

        // Count code blocks
        Matcher codeBlockMatcher = CODE_BLOCK_PATTERN.matcher(markdown);
        while (codeBlockMatcher.find()) {
            String language = codeBlockMatcher.group(1);
            structure.addCodeBlock(language.isEmpty() ? "plaintext" : language);
        }

        // Count links
        Long linkCount = LINK_PATTERN.matcher(markdown).results().count();
        structure.setLinkCount((int) linkCount);

        // Count images
        Long imageCount = IMAGE_PATTERN.matcher(markdown).results().count();
        structure.setImageCount((int) imageCount);

        return structure;
    }

    /**
     * Extract table of contents from markdown headings
     */
    public List<TocEntry> extractTableOfContents(String markdown) {
        List<TocEntry> toc = new ArrayList<>();
        Matcher matcher = HEADING_PATTERN.matcher(markdown);

        while (matcher.find()) {
            int level = matcher.group(1).length();
            String text = matcher.group(2).trim();

            // Skip H1 level in TOC (usually document title)
            if (level > 1) {
                String anchor = text.toLowerCase()
                    .replaceAll("[^a-z0-9]", "-")
                    .replaceAll("-+", "-")
                    .replaceAll("^-|-$", "");

                toc.add(TocEntry.builder()
                    .level(level)
                    .text(text)
                    .anchor(anchor)
                    .build());
            }
        }

        return toc;
    }

    /**
     * Generate markdown with table of contents prepended
     */
    public String prependTableOfContents(String markdown) {
        List<TocEntry> toc = extractTableOfContents(markdown);

        if (toc.isEmpty()) {
            return markdown;
        }

        StringBuilder tocMarkdown = new StringBuilder("## Table of Contents\n\n");

        for (TocEntry entry : toc) {
            String indent = "  ".repeat(Math.max(0, entry.level - 2));
            tocMarkdown.append(indent).append("- [").append(entry.text).append("](#")
                .append(entry.anchor).append(")\n");
        }

        tocMarkdown.append("\n---\n\n");
        return tocMarkdown.toString() + markdown;
    }

    /**
     * Calculate estimated read time in minutes
     */
    public int estimateReadTimeMinutes(String markdown) {
        // Average reading speed: 200 words per minute
        int wordCount = markdown.split("\\s+").length;
        return Math.max(1, wordCount / 200);
    }

    /**
     * Get word count
     */
    public int getWordCount(String markdown) {
        if (markdown == null || markdown.isEmpty()) {
            return 0;
        }
        return markdown.split("\\s+").length;
    }

    private boolean hasValidStructure(String markdown) {
        // Must have at least one heading
        return HEADING_PATTERN.matcher(markdown).find();
    }

    private void validateCodeBlocks(String markdown, ValidationResult result) {
        Matcher matcher = CODE_BLOCK_PATTERN.matcher(markdown);
        int openCount = 0;

        while (matcher.find()) {
            openCount++;
        }

        // Code blocks must appear in pairs (opening and closing backticks)
        if (openCount % 2 != 0) {
            result.addWarning("Unmatched code block markers (``` mismatch)");
        }
    }

    private void validateLinks(String markdown, ValidationResult result) {
        Matcher matcher = LINK_PATTERN.matcher(markdown);

        while (matcher.find()) {
            String url = matcher.group(2);
            if (!isValidUrl(url)) {
                result.addWarning("Invalid URL detected: " + url);
            }
        }
    }

    private void checkCommonIssues(String markdown, ValidationResult result) {
        // Check for trailing whitespace
        if (markdown.matches(".*\\s+$")) {
            result.addWarning("Content has trailing whitespace");
        }

        // Check for multiple consecutive blank lines
        if (markdown.contains("\n\n\n")) {
            result.addWarning("Contains multiple consecutive blank lines");
        }

        // Check for mixed list styles
        boolean hasUnordered = LIST_PATTERN.matcher(markdown).find();
        boolean hasOrdered = ORDERED_LIST_PATTERN.matcher(markdown).find();

        if (hasUnordered && hasOrdered) {
            result.addWarning("Mixed list styles (unordered and ordered)");
        }
    }

    private boolean isValidUrl(String url) {
        // Simple URL validation - allows relative and absolute URLs
        if (url.startsWith("#") || url.startsWith("/") || url.startsWith("./") || url.startsWith("../")) {
            return true; // Relative or anchor link
        }

        return url.matches("https?://.*") || url.matches("mailto:.*") || url.matches("ftp://.*");
    }

    // Data class for validation result
    public static class ValidationResult {
        private boolean isValid;
        private List<String> errors = new ArrayList<>();
        private List<String> warnings = new ArrayList<>();

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private boolean isValid = true;
            private List<String> errors = new ArrayList<>();
            private List<String> warnings = new ArrayList<>();

            public Builder isValid(boolean valid) {
                this.isValid = valid;
                return this;
            }

            public ValidationResult build() {
                ValidationResult result = new ValidationResult();
                result.isValid = this.isValid;
                result.errors = this.errors;
                result.warnings = this.warnings;
                return result;
            }
        }

        public void addError(String error) {
            this.errors.add(error);
        }

        public void addWarning(String warning) {
            this.warnings.add(warning);
        }

        public void setIsValid(boolean valid) {
            this.isValid = valid;
        }

        public boolean isValid() {
            return isValid;
        }

        public List<String> getErrors() {
            return errors;
        }

        public List<String> getWarnings() {
            return warnings;
        }
    }

    // Data class for markdown structure
    public static class MarkdownStructure {
        private List<HeadingEntry> headings = new ArrayList<>();
        private Map<String, Integer> codeBlocksByLanguage = new HashMap<>();
        private int linkCount = 0;
        private int imageCount = 0;

        public void addHeading(int level, String text) {
            this.headings.add(new HeadingEntry(level, text));
        }

        public void addCodeBlock(String language) {
            this.codeBlocksByLanguage.merge(language, 1, Integer::sum);
        }

        public List<HeadingEntry> getHeadings() {
            return headings;
        }

        public Map<String, Integer> getCodeBlocksByLanguage() {
            return codeBlocksByLanguage;
        }

        public int getLinkCount() {
            return linkCount;
        }

        public void setLinkCount(int count) {
            this.linkCount = count;
        }

        public int getImageCount() {
            return imageCount;
        }

        public void setImageCount(int count) {
            this.imageCount = count;
        }

        public static class HeadingEntry {
            public int level;
            public String text;

            public HeadingEntry(int level, String text) {
                this.level = level;
                this.text = text;
            }
        }
    }

    // Data class for TOC entries
    public static class TocEntry {
        private int level;
        private String text;
        private String anchor;

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private int level;
            private String text;
            private String anchor;

            public Builder level(int level) {
                this.level = level;
                return this;
            }

            public Builder text(String text) {
                this.text = text;
                return this;
            }

            public Builder anchor(String anchor) {
                this.anchor = anchor;
                return this;
            }

            public TocEntry build() {
                TocEntry entry = new TocEntry();
                entry.level = this.level;
                entry.text = this.text;
                entry.anchor = this.anchor;
                return entry;
            }
        }

        public int getLevel() {
            return level;
        }

        public String getText() {
            return text;
        }

        public String getAnchor() {
            return anchor;
        }
    }
}
