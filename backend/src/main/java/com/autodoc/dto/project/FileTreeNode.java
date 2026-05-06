package com.autodoc.dto.project;

import java.util.List;

public record FileTreeNode(
    String name,
    String type,
    int depth,
    List<FileTreeNode> children
) {
}
