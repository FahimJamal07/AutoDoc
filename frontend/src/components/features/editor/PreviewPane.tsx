import React from 'react';
import { ReadmePreview } from '../../shared/ReadmePreview';
import type { ReadmeSection } from '../../../types/editor';

interface Props {
  sections: ReadmeSection[];
}

export const PreviewPane: React.FC<Props> = ({ sections }) => {
  const combined = sections.map((s) => `## ${s.title}\n\n${s.content}`).join('\n\n');

  return (
    <ReadmePreview
      markdown={combined}
      metadata={{ generationMethod: 'manual', generatedAt: new Date().toISOString() }}
      showTableOfContents={false}
      collapsibleSections={false}
      className="max-h-[70vh] overflow-auto"
    />
  );
};
