import React from 'react';
import { FileUpload } from '../../components/features/upload/FileUpload';
import { useTemplatePreview, useTemplates } from '../../hooks/useTemplates';
import { ReadmePreview } from '../../components/shared/ReadmePreview';

export const GeneratorPage: React.FC = () => {
  const { data: templates } = useTemplates();
  const previewMutation = useTemplatePreview();
  const [selectedTemplateId, setSelectedTemplateId] = React.useState<string>('');
  const [tone, setTone] = React.useState('technical');
  const [sections, setSections] = React.useState('Overview, Installation, Usage, License');

  const onPreviewTemplate = async () => {
    if (!selectedTemplateId) return;
    await previewMutation.mutateAsync({
      templateId: Number(selectedTemplateId),
      projectName: 'My Project',
      projectDescription: 'Describe your project here.',
      language: 'TypeScript',
      tone,
      includedSections: sections.split(',').map((s) => s.trim()).filter(Boolean),
    });
  };

  return (
    <div className="min-h-screen p-4 md:p-6 lg:p-8 bg-gray-50 dark:bg-[#071022]">
      <h1 className="text-2xl font-semibold mb-4">Generator</h1>
      <div className="grid gap-4 lg:grid-cols-[420px_minmax(0,1fr)]">
        <div className="rounded-xl border border-gray-200 dark:border-[#1e293b] bg-white dark:bg-[#071022] p-4 space-y-3">
          <h2 className="font-semibold">Template Configuration</h2>
          <div>
            <label className="text-sm font-medium">Template</label>
            <select
              value={selectedTemplateId}
              onChange={(e) => setSelectedTemplateId(e.target.value)}
              className="mt-1 w-full border rounded px-3 py-2 bg-white dark:bg-[#0b1220]"
            >
              <option value="">Select template</option>
              {(templates ?? []).map((t) => (
                <option key={t.id} value={t.id}>{t.name} ({t.builtIn ? 'built-in' : 'custom'})</option>
              ))}
            </select>
          </div>

          <div>
            <label className="text-sm font-medium">Tone</label>
            <select value={tone} onChange={(e) => setTone(e.target.value)} className="mt-1 w-full border rounded px-3 py-2 bg-white dark:bg-[#0b1220]">
              <option value="formal">Formal</option>
              <option value="casual">Casual</option>
              <option value="technical">Technical</option>
              <option value="conversational">Conversational</option>
            </select>
          </div>

          <div>
            <label className="text-sm font-medium">Included sections</label>
            <input
              value={sections}
              onChange={(e) => setSections(e.target.value)}
              className="mt-1 w-full border rounded px-3 py-2 bg-white dark:bg-[#0b1220]"
              placeholder="Overview, Installation, Usage"
            />
          </div>

          <button
            type="button"
            onClick={onPreviewTemplate}
            disabled={!selectedTemplateId || previewMutation.isPending}
            className="px-3 py-2 rounded bg-blue-600 text-white hover:bg-blue-700 disabled:opacity-60"
          >
            Preview Template
          </button>

          <div className="max-w-3xl">
            <FileUpload />
          </div>
        </div>

        <ReadmePreview
          markdown={previewMutation.data?.previewMarkdown ?? '# README Preview\n\nPick a template and click Preview.'}
          metadata={{ generationMethod: 'manual', lastEditedAt: new Date().toISOString() }}
        />
      </div>

      <div className="mt-4 text-sm text-gray-500 dark:text-gray-400">
        Need advanced template editing? Go to <a className="text-blue-600 underline" href="/templates">Templates</a>.
      </div>

    </div>
  );
};
