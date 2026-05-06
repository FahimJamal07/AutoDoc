package com.autodoc.util;

import com.autodoc.dto.project.FileTreeNode;
import com.autodoc.exception.FileProcessingException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ZipFileUtil {

    private static final int MAX_FILE_SIZE = 50 * 1024 * 1024; // 50 MB
    private static final long MAX_EXTRACT_SIZE = 500 * 1024 * 1024; // 500 MB max extracted

    public int countFiles(byte[] fileBytes) {
        if (fileBytes == null || fileBytes.length == 0) {
            return 0;
        }

        int fileCount = 0;
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(fileBytes))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.isDirectory()) {
                    fileCount++;
                }
            }
        } catch (IOException e) {
            throw new FileProcessingException("Failed to process zip file", e);
        }
        return fileCount;
    }

    public FileTreeNode buildFileTree(byte[] fileBytes) {
        if (fileBytes == null || fileBytes.length == 0) {
            throw new FileProcessingException("Empty file provided", null);
        }

        Map<String, FileTreeNode> nodes = new HashMap<>();
        FileTreeNode root = new FileTreeNode("root", "folder", 0, new ArrayList<>());
        nodes.put("", root);

        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(fileBytes))) {
            ZipEntry entry;
            long totalExtracted = 0;

            while ((entry = zis.getNextEntry()) != null) {
                totalExtracted += entry.getSize();
                if (totalExtracted > MAX_EXTRACT_SIZE) {
                    throw new FileProcessingException("Extracted size exceeds maximum limit", null);
                }

                String[] parts = entry.getName().split("/");
                String parentPath = "";

                for (int i = 0; i < parts.length; i++) {
                    String part = parts[i];
                    if (part.isEmpty()) continue;

                    String currentPath = parentPath.isEmpty() ? part : parentPath + "/" + part;

                    if (!nodes.containsKey(currentPath)) {
                        String type = (i == parts.length - 1 && !entry.isDirectory()) ? "file" : "folder";
                        FileTreeNode node = new FileTreeNode(part, type, i, new ArrayList<>());
                        nodes.put(currentPath, node);

                        FileTreeNode parent = nodes.get(parentPath);
                        if (parent != null) {
                            parent.children().add(node);
                        }
                    }

                    parentPath = currentPath;
                }
            }
        } catch (IOException e) {
            throw new FileProcessingException("Failed to build file tree", e);
        }

        return root;
    }

    public String detectPrimaryLanguage(byte[] fileBytes) {
        if (fileBytes == null || fileBytes.length == 0) {
            return null;
        }

        Map<String, Integer> languageCount = new HashMap<>();
        Map<String, String> extensionToLanguage = Map.ofEntries(
            Map.entry("java", "Java"),
            Map.entry("kt", "Kotlin"),
            Map.entry("py", "Python"),
            Map.entry("js", "JavaScript"),
            Map.entry("ts", "TypeScript"),
            Map.entry("jsx", "JavaScript"),
            Map.entry("tsx", "TypeScript"),
            Map.entry("go", "Go"),
            Map.entry("rs", "Rust"),
            Map.entry("rb", "Ruby"),
            Map.entry("php", "PHP"),
            Map.entry("cs", "C#"),
            Map.entry("cpp", "C++"),
            Map.entry("c", "C"),
            Map.entry("swift", "Swift"),
            Map.entry("m", "Objective-C")
        );

        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(fileBytes))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.isDirectory()) {
                    String filename = entry.getName().toLowerCase();
                    String ext = filename.substring(filename.lastIndexOf('.') + 1);

                    if (extensionToLanguage.containsKey(ext)) {
                        String lang = extensionToLanguage.get(ext);
                        languageCount.put(lang, languageCount.getOrDefault(lang, 0) + 1);
                    }
                }
            }
        } catch (IOException e) {
            log.warn("Failed to detect language from zip", e);
            return null;
        }

        return languageCount.isEmpty() ? null :
            languageCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }
}
