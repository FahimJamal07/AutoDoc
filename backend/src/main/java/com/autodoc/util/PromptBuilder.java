package com.autodoc.util;

import com.autodoc.dto.project.FileTreeNode;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PromptBuilder {

    public enum ReadmeTemplate {
        STANDARD,      // Comprehensive with all standard sections
        MINIMAL,       // Lightweight, core sections only
        DETAILED,      // Deep technical documentation
        QUICK_START,   // Focus on getting started quickly
        ENTERPRISE     // Professional and formal
    }

    public enum ReadmeTone {
        FORMAL("formal and professional"),
        CASUAL("casual and friendly"),
        TECHNICAL("technical and precise"),
        CONVERSATIONAL("conversational and approachable");

        private final String description;

        ReadmeTone(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Build a comprehensive README generation prompt.
     *
     * @param projectName The name of the project
     * @param description Project description
     * @param language Primary programming language
     * @param fileTree The project file structure
     * @param keyFiles Contents of important files (package.json, pom.xml, etc.)
     * @param template README template style
     * @param tone Writing tone for README
     * @return Complete prompt for LLM
     */
    public String buildReadmePrompt(
        String projectName,
        String description,
        String language,
        FileTreeNode fileTree,
        String keyFiles,
        ReadmeTemplate template,
        ReadmeTone tone) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("You are an expert technical writer specializing in README documentation. ");
        prompt.append("Generate a professional, well-structured README.md file for the following project:\n\n");

        // Project metadata
        prompt.append("## PROJECT INFORMATION\n");
        prompt.append("Project Name: ").append(projectName).append("\n");
        prompt.append("Primary Language: ").append(language).append("\n");
        if (description != null && !description.isEmpty()) {
            prompt.append("Description: ").append(description).append("\n");
        }
        prompt.append("\n");

        // File structure
        prompt.append("## PROJECT STRUCTURE\n");
        prompt.append(formatFileTree(fileTree)).append("\n\n");

        // Key configurations
        if (keyFiles != null && !keyFiles.isEmpty()) {
            prompt.append("## KEY PROJECT FILES\n");
            prompt.append(keyFiles).append("\n\n");
        }

        // Template-specific instructions
        prompt.append(getTemplateInstructions(template)).append("\n");

        // Tone instructions
        prompt.append("Write in a ").append(tone.getDescription()).append(" tone.\n\n");

        // Output format
        prompt.append("## OUTPUT REQUIREMENTS\n");
        prompt.append("- Generate ONLY the README.md content (no explanations before or after)\n");
        prompt.append("- Use proper Markdown formatting\n");
        prompt.append("- Include code blocks with syntax highlighting when relevant\n");
        prompt.append("- Make sections collapsible where appropriate\n");
        prompt.append("- Focus on clarity and completeness\n\n");

        prompt.append("Start generating the README.md now:\n\n");

        return prompt.toString();
    }

    /**
     * Build a prompt for generating specific README sections.
     *
     * @param projectName Project name
     * @param section The section to generate (e.g., "Installation", "Usage", "API Reference")
     * @param projectInfo Context about the project
     * @param language Programming language
     * @return Prompt for generating the section
     */
    public String buildSectionPrompt(
        String projectName,
        String section,
        String projectInfo,
        String language) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("Generate a README section for a ").append(language)
            .append(" project named '").append(projectName).append("'.\n\n");

        prompt.append("Project Information:\n")
            .append(projectInfo).append("\n\n");

        prompt.append("Generate ONLY the '").append(section).append("' section in Markdown format.\n");
        prompt.append("Make it comprehensive, clear, and appropriate for the project type.\n");
        prompt.append("Include code examples where relevant.\n\n");

        prompt.append("Start generating the section now:\n\n");

        return prompt.toString();
    }

    /**
     * Build a prompt for analyzing project dependencies.
     *
     * @param projectName Project name
     * @param language Programming language
     * @param dependenciesFile Contents of dependencies file (package.json, pom.xml, requirements.txt, etc.)
     * @return Prompt for analyzing dependencies
     */
    public String buildDependenciesAnalysisPrompt(
        String projectName,
        String language,
        String dependenciesFile) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("Analyze the dependencies for a ").append(language).append(" project named '")
            .append(projectName).append("'.\n\n");

        prompt.append("Dependencies file content:\n```\n").append(dependenciesFile).append("\n```\n\n");

        prompt.append("Provide:\n");
        prompt.append("1. Brief description of what each major dependency does\n");
        prompt.append("2. Why these dependencies were likely chosen\n");
        prompt.append("3. Any potential security or compatibility concerns\n");
        prompt.append("4. Suggestions for the Dependencies section of README\n\n");

        return prompt.toString();
    }

    /**
     * Build a prompt for generating quick start guide.
     *
     * @param projectName Project name
     * @param language Programming language
     * @param fileStructure Project file structure
     * @return Prompt for quick start guide
     */
    public String buildQuickStartPrompt(
        String projectName,
        String language,
        String fileStructure) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("Generate a comprehensive Quick Start guide for ").append(projectName)
            .append(" (").append(language).append(" project).\n\n");

        prompt.append("Project structure:\n").append(fileStructure).append("\n\n");

        prompt.append("Include:\n");
        prompt.append("1. Prerequisites (software/versions needed)\n");
        prompt.append("2. Step-by-step installation from clean system\n");
        prompt.append("3. Basic usage / running the project\n");
        prompt.append("4. Verifying the setup works\n");
        prompt.append("5. Troubleshooting common issues\n\n");

        prompt.append("Format as Markdown with clear code blocks for commands.\n\n");

        return prompt.toString();
    }

    /**
     * Build a prompt for generating API documentation section.
     *
     * @param projectName Project name
     * @param apiContext Description of API structure
     * @return Prompt for API documentation
     */
    public String buildApiDocumentationPrompt(
        String projectName,
        String apiContext) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("Generate API documentation for ").append(projectName).append(".\n\n");

        prompt.append("API Context:\n").append(apiContext).append("\n\n");

        prompt.append("Generate:\n");
        prompt.append("1. Overview of the API\n");
        prompt.append("2. Authentication method (if applicable)\n");
        prompt.append("3. Main endpoints with method, path, and description\n");
        prompt.append("4. Request/response examples\n");
        prompt.append("5. Error handling information\n");
        prompt.append("6. Rate limiting (if applicable)\n\n");

        prompt.append("Format as Markdown with clear tables for endpoints.\n\n");

        return prompt.toString();
    }

    /**
     * Get template-specific instructions for README generation.
     */
    private String getTemplateInstructions(ReadmeTemplate template) {
        return switch (template) {
            case STANDARD -> """
                ## TEMPLATE: STANDARD
                Include these sections:
                - Overview / Description
                - Features
                - Getting Started (Prerequisites, Installation, Quick Start)
                - Usage / Examples
                - Project Structure
                - Dependencies / Requirements
                - Configuration
                - Building / Running tests
                - API Reference (if applicable)
                - Contributing
                - License
                """;
            case MINIMAL -> """
                ## TEMPLATE: MINIMAL
                Include only essential sections:
                - Description
                - Getting Started
                - Usage
                - License
                Keep it concise and focused.
                """;
            case DETAILED -> """
                ## TEMPLATE: DETAILED
                Include comprehensive sections:
                - Executive Summary
                - Overview / Description
                - Features
                - Architecture Overview
                - Technical Details
                - Installation & Setup (with troubleshooting)
                - Usage Guide
                - Configuration Options
                - API / Module Documentation
                - Development Guide
                - Testing Strategy
                - Performance Considerations
                - Security Considerations
                - Contributing & Development Setup
                - License
                - Additional Resources
                """;
            case QUICK_START -> """
                ## TEMPLATE: QUICK_START
                Focus on getting users started immediately:
                - Brief Description
                - 30-second Install
                - Hello World Example
                - Next Steps / Common Tasks
                - Help / Resources
                """;
            case ENTERPRISE -> """
                ## TEMPLATE: ENTERPRISE
                Professional enterprise-grade documentation:
                - Executive Summary
                - Compliance & Security Overview
                - System Requirements
                - Installation & Deployment
                - Configuration Management
                - API Documentation
                - Monitoring & Logging
                - Disaster Recovery
                - Support & Maintenance
                - License & Warranty
                - Appendices
                """;
        };
    }

    /**
     * Format file tree for prompt inclusion.
     */
    private String formatFileTree(FileTreeNode root) {
        StringBuilder sb = new StringBuilder();
        formatFileTreeRecursive(root, sb, 0);
        return sb.toString();
    }

    private void formatFileTreeRecursive(FileTreeNode node, StringBuilder sb, int depth) {
        if (depth > 0) {
            String indent = "  ".repeat(Math.min(depth, 10)); // Limit depth to prevent huge output
            sb.append(indent);

            if ("folder".equals(node.type())) {
                sb.append("📁 ");
            } else {
                sb.append("📄 ");
            }
            sb.append(node.name()).append("\n");
        }

        // Only show first level of children for brevity if tree is deep
        if (depth < 3 && node.children() != null) {
            for (FileTreeNode child : node.children()) {
                formatFileTreeRecursive(child, sb, depth + 1);
            }
        }
    }

    /**
     * Extract key files content from project for context.
     * Identifies and summarizes package.json, pom.xml, requirements.txt, go.mod, etc.
     *
     * @param language Programming language
     * @return Summary of key files
     */
    public String generateKeyFilesSummary(String language) {
        return switch (language != null ? language.toLowerCase() : "") {
            case "java" -> """
                Key Files to Look For:
                - pom.xml or build.gradle: Build configuration and dependencies
                - src/main/java: Application source code
                - README.md (existing): Document basic structure
                """;
            case "python" -> """
                Key Files to Look For:
                - requirements.txt or pyproject.toml: Dependencies
                - setup.py: Package setup
                - main.py or __main__.py: Entry point
                """;
            case "javascript", "typescript" -> """
                Key Files to Look For:
                - package.json: Dependencies and scripts
                - tsconfig.json (TypeScript): Type configuration
                - src/index.ts or src/index.js: Entry point
                """;
            case "go" -> """
                Key Files to Look For:
                - go.mod: Module definition and dependencies
                - go.sum: Dependency checksums
                - main.go: Entry point
                """;
            case "rust" -> """
                Key Files to Look For:
                - Cargo.toml: Package and dependencies
                - src/main.rs or src/lib.rs: Source code
                """;
            default -> "Identify key configuration files for the project type.";
        };
    }
}
