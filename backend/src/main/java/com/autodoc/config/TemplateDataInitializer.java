package com.autodoc.config;

import com.autodoc.entity.ReadmeTemplate;
import com.autodoc.repository.ReadmeTemplateRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class TemplateDataInitializer implements CommandLineRunner {

    private final ReadmeTemplateRepository templateRepository;

    public TemplateDataInitializer(ReadmeTemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    @Override
    public void run(String... args) {
        seedIfMissing("standard", "Standard", "Balanced template for most projects", "technical", "Overview\nFeatures\nInstallation\nUsage\nConfiguration\nContributing\nLicense", standardTemplate());
        seedIfMissing("minimal", "Minimal", "Compact template for simple projects", "friendly", "Overview\nInstallation\nUsage\nLicense", minimalTemplate());
        seedIfMissing("comprehensive", "Comprehensive", "Detailed template with advanced sections", "formal", "Executive Summary\nArchitecture\nInstallation\nUsage\nTesting\nDeployment\nTroubleshooting\nContributing\nLicense", comprehensiveTemplate());
    }

    private void seedIfMissing(
        String key,
        String name,
        String description,
        String tone,
        String sections,
        String markdown
    ) {
        if (templateRepository.findLatestActiveByTemplateKey(key).isPresent()) {
            return;
        }

        ReadmeTemplate template = new ReadmeTemplate();
        template.setTemplateKey(key);
        template.setName(name);
        template.setDescription(description);
        template.setBuiltIn(true);
        template.setVersionNumber(1);
        template.setDefaultTone(tone);
        template.setSectionsJson(sections);
        template.setTemplateMarkdown(markdown);
        templateRepository.save(template);
    }

    private String standardTemplate() {
        return """
            # {{projectName}}

            {{projectDescription}}

            ## Overview
            This README is generated in a {{tone}} style for a {{language}} project.

            ## Features
            - Clear architecture
            - Practical examples
            - Easy onboarding

            ## Installation
            ```bash
            # install dependencies
            ```

            ## Usage
            ```bash
            # run the project
            ```

            ## Configuration
            Add environment variables and runtime flags here.

            ## Contributing
            Contributions are welcome. Please open an issue first.

            ## License
            Add your license details.

            _Generated at {{generatedAt}}._
            """;
    }

    private String minimalTemplate() {
        return """
            # {{projectName}}

            {{projectDescription}}

            ## Installation
            ```bash
            # install
            ```

            ## Usage
            ```bash
            # start
            ```

            ## License
            MIT
            """;
    }

    private String comprehensiveTemplate() {
        return """
            # {{projectName}}

            ## Executive Summary
            {{projectDescription}}

            ## Architecture
            Describe key modules, data flow, and boundaries.

            ## Installation
            ```bash
            # install dependencies
            ```

            ## Usage
            ```bash
            # run locally
            ```

            ## Testing
            ```bash
            # run test suite
            ```

            ## Deployment
            Document deployment targets and CI/CD steps.

            ## Troubleshooting
            - Common issue 1
            - Common issue 2

            ## Contributing
            Follow coding style, tests, and PR rules.

            ## License
            Add license and legal notices.
            """;
    }
}
