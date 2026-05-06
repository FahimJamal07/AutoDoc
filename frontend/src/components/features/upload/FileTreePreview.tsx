import React from 'react';
import type { FileTreeNode } from '../../../types/upload';

interface Props {
  tree?: FileTreeNode[];
}

const Node: React.FC<{ node: FileTreeNode; level?: number }> = ({ node, level = 0 }) => (
  <div className="pl-2">
    <div className="flex items-center gap-2">
      <div className="text-xs text-gray-500">{node.type === 'directory' ? '📁' : '📄'}</div>
      <div className="text-sm truncate">{node.name}</div>
    </div>
    {node.children && node.children.length > 0 && (
      <div className="pl-4 mt-1">
        {node.children.map((c) => (
          <Node key={c.path} node={c} level={level + 1} />
        ))}
      </div>
    )}
  </div>
);

export const FileTreePreview: React.FC<Props> = ({ tree }) => {
  if (!tree || tree.length === 0) return <div className="text-sm text-gray-500">No file tree available.</div>;

  return (
    <div className="p-3 bg-white dark:bg-[#071022] border border-gray-100 dark:border-[#1e293b] rounded">
      <h4 className="text-sm font-semibold mb-2">Extracted File Tree</h4>
      <div className="space-y-1 max-h-80 overflow-auto">
        {tree.map((n) => (
          <Node key={n.path} node={n} />
        ))}
      </div>
    </div>
  );
};
