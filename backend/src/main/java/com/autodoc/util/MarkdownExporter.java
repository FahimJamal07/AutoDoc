package com.autodoc.util;

import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MarkdownExporter {

    private static final Pattern HEADING_PATTERN = Pattern.compile("^(#{1,6})\\s+(.+)$", Pattern.MULTILINE);
    private static final Pattern BOLD_PATTERN = Pattern.compile("\\*\\*(.+?)\\*\\*");
    private static final Pattern ITALIC_PATTERN = Pattern.compile("\\*(.+?)\\*|_(.+?)_");
    private static final Pattern CODE_PATTERN = Pattern.compile("`([^`]+)`");
    private static final Pattern LINK_PATTERN = Pattern.compile("\\[([^\\]]+)\\]\\(([^)]+)\\)");
    private static final Pattern IMAGE_PATTERN = Pattern.compile("!\\[([^\\]]*)\\]\\(([^)]+)\\)");
    private static final Pattern CODEBLOCK_PATTERN = Pattern.compile("```([a-zA-Z0-9]*)\\n([\\s\\S]*?)```");
    private static final Pattern BLOCKQUOTE_PATTERN = Pattern.compile("^>\\s+(.+)$", Pattern.MULTILINE);
    private static final Pattern LIST_PATTERN = Pattern.compile("^\\s*[-*+]\\s+(.+)$", Pattern.MULTILINE);
    private static final Pattern ORDERED_LIST_PATTERN = Pattern.compile("^\\s*\\d+\\.\\s+(.+)$", Pattern.MULTILINE);
    private static final Pattern TABLE_PATTERN = Pattern.compile("^\\|.*?\\|$", Pattern.MULTILINE);
    private static final Pattern HORIZONTAL_RULE_PATTERN = Pattern.compile("^(---|-{3,}|\\*{3,}|_{3,})$", Pattern.MULTILINE);

    /**
     * Convert markdown to HTML
     */
    public String markdownToHtml(String markdown) {
        if (markdown == null || markdown.isEmpty()) {
            return "<p></p>";
        }

        String html = markdown;

        // Escape existing HTML characters first
        html = escapeHtml(html);

        // Process code blocks before inline elements (to prevent nested replacements)
        html = processCodeBlocks(html);

        // Process headings
        html = HEADING_PATTERN.matcher(html).replaceAll((m) -> {
            int level = m.group(1).length();
            String text = m.group(2);
            return "<h" + level + ">" + text + "</h" + level + ">";
        });

        // Process horizontal rules
        html = HORIZONTAL_RULE_PATTERN.matcher(html).replaceAll("<hr>");

        // Process blockquotes
        html = BLOCKQUOTE_PATTERN.matcher(html).replaceAll("<blockquote><p>$1</p></blockquote>");

        // Process tables
        html = processTables(html);

        // Process lists (must be before inline formatting)
        html = processLists(html);

        // Process inline formatting
        html = BOLD_PATTERN.matcher(html).replaceAll("<strong>$1</strong>");
        html = ITALIC_PATTERN.matcher(html).replaceAll("<em>$1</em>");
        html = CODE_PATTERN.matcher(html).replaceAll("<code>$1</code>");

        // Process links and images
        html = LINK_PATTERN.matcher(html).replaceAll("<a href=\"$2\">$1</a>");
        html = IMAGE_PATTERN.matcher(html).replaceAll("<img src=\"$2\" alt=\"$1\" />");

        // Process line breaks
        html = html.replaceAll("\n\n", "</p><p>");
        html = html.replaceAll("\n", "<br>");

        // Wrap in paragraphs
        if (!html.contains("<h") && !html.contains("<blockquote") && !html.contains("<hr") 
            && !html.contains("<table") && !html.contains("<ul") && !html.contains("<ol")) {
            html = "<p>" + html + "</p>";
        }

        return wrapInHtmlStructure(html);
    }

    /**
     * Convert markdown to plain text (strip formatting)
     */
    public String markdownToPlainText(String markdown) {
        if (markdown == null) {
            return "";
        }

        String text = markdown;

        // Remove markdown formatting
        text = text.replaceAll("^#+\\s+", ""); // Headings
        text = text.replaceAll("[*_]", ""); // Bold, italic
        text = text.replaceAll("`", ""); // Inline code
        text = text.replaceAll("\\[([^\\]]+)\\]\\([^)]+\\)", "$1"); // Links
        text = text.replaceAll("!\\[([^\\]]*)\\]\\([^)]+\\)", "$1"); // Images
        text = text.replaceAll(">\\s+", ""); // Blockquotes
        text = text.replaceAll("^[-*+]\\s+", ""); // Lists
        text = text.replaceAll("(?m)^---.*", ""); // Horizontal rules

        return text.trim();
    }

    /**
     * Estimate PDF file size based on markdown content
     * Used for checking if export is feasible
     */
    public long estimatePdfSize(String markdown) {
        // Rough estimation: 1 character ≈ 2-3 bytes in PDF
        // Add overhead for formatting (~30KB base)
        if (markdown == null) {
            return 0;
        }
        return 30000 + (markdown.length() * 3);
    }

    private String processCodeBlocks(String markdown) {
        StringBuffer result = new StringBuffer();
        var matcher = CODEBLOCK_PATTERN.matcher(markdown);

        while (matcher.find()) {
            String language = matcher.group(1).isEmpty() ? "plaintext" : matcher.group(1);
            String code = matcher.group(2);
            
            // Escape HTML in code
            code = escapeHtml(code);
            
            String replacement = "<pre><code class=\"language-" + language + "\">" + code + "</code></pre>";
            matcher.appendReplacement(result, java.util.regex.Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private String processTables(String markdown) {
        // Simple table processing - convert markdown tables to HTML tables
        String[] lines = markdown.split("\n");
        StringBuilder result = new StringBuilder();
        boolean inTable = false;
        StringBuilder tableHtml = new StringBuilder();

        for (String line : lines) {
            if (TABLE_PATTERN.matcher(line).find()) {
                if (!inTable) {
                    inTable = true;
                    tableHtml = new StringBuilder("<table>\n<tbody>\n");
                }

                String[] cells = line.split("\\|");
                tableHtml.append("<tr>");

                for (int i = 1; i < cells.length - 1; i++) {
                    tableHtml.append("<td>").append(cells[i].trim()).append("</td>");
                }

                tableHtml.append("</tr>\n");
            } else {
                if (inTable) {
                    inTable = false;
                    result.append(tableHtml).append("</tbody>\n</table>\n");
                }
                result.append(line).append("\n");
            }
        }

        if (inTable) {
            result.append(tableHtml).append("</tbody>\n</table>\n");
        }

        return result.toString();
    }

    private String processLists(String markdown) {
        StringBuilder result = new StringBuilder();
        String[] lines = markdown.split("\n");
        boolean inUnorderedList = false;
        boolean inOrderedList = false;

        for (String line : lines) {
            if (LIST_PATTERN.matcher(line).find()) {
                if (!inUnorderedList) {
                    if (inOrderedList) {
                        result.append("</ol>\n");
                        inOrderedList = false;
                    }
                    result.append("<ul>\n");
                    inUnorderedList = true;
                }
                var matcher = LIST_PATTERN.matcher(line);
                if (matcher.find()) {
                    result.append("<li>").append(matcher.group(1)).append("</li>\n");
                }
            } else if (ORDERED_LIST_PATTERN.matcher(line).find()) {
                if (!inOrderedList) {
                    if (inUnorderedList) {
                        result.append("</ul>\n");
                        inUnorderedList = false;
                    }
                    result.append("<ol>\n");
                    inOrderedList = true;
                }
                var matcher = ORDERED_LIST_PATTERN.matcher(line);
                if (matcher.find()) {
                    result.append("<li>").append(matcher.group(1)).append("</li>\n");
                }
            } else {
                if (inUnorderedList) {
                    result.append("</ul>\n");
                    inUnorderedList = false;
                }
                if (inOrderedList) {
                    result.append("</ol>\n");
                    inOrderedList = false;
                }
                result.append(line).append("\n");
            }
        }

        if (inUnorderedList) {
            result.append("</ul>\n");
        }
        if (inOrderedList) {
            result.append("</ol>\n");
        }

        return result.toString();
    }

    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }

    private String wrapInHtmlStructure(String bodyHtml) {
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>README</title>
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; line-height: 1.6; color: #333; max-width: 900px; margin: 0 auto; padding: 20px; }
                    h1 { font-size: 2em; margin-top: 0; }
                    h2 { font-size: 1.5em; margin-top: 0.5em; border-bottom: 2px solid #eee; padding-bottom: 0.3em; }
                    h3 { font-size: 1.2em; }
                    code { background: #f6f8fa; padding: 0.2em 0.4em; border-radius: 3px; font-family: 'Courier New', monospace; }
                    pre { background: #f6f8fa; padding: 16px; border-radius: 6px; overflow-x: auto; }
                    pre code { background: none; padding: 0; }
                    blockquote { border-left: 4px solid #ddd; margin: 0; padding-left: 16px; color: #666; }
                    a { color: #0366d6; text-decoration: none; }
                    a:hover { text-decoration: underline; }
                    img { max-width: 100%; height: auto; }
                    table { border-collapse: collapse; width: 100%; }
                    td { border: 1px solid #ddd; padding: 12px; }
                    hr { border: none; border-top: 2px solid #eee; margin: 24px 0; }
                </style>
            </head>
            <body>
                """ + bodyHtml + """
            </body>
            </html>
            """;
    }
}
