import React from 'react';
import { ReadmePreview } from '../../shared/ReadmePreview';
import {
  useCreateTemplate,
  useCreateTemplateVersion,
  useTemplatePreview,
  useTemplates,
  useTemplateVersions,
} from '../../../hooks/useTemplates';

const DEFAULT_SECTIONS = ['Overview', 'Features', 'Installation', 'Usage', 'Configuration', 'Contributing', 'License'];

const TONES = ['formal', 'casual', 'technical', 'conversational'];

export const TemplateManager: React.FC = () => {
  const { data: templates, isLoading } = useTemplates();

  const [selectedId, setSelectedId] = React.useState<string | null>(null);
  const [name, setName] = React.useState('My Custom Template');
  const [templateKey, setTemplateKey] = React.useState('my-custom-template');
  const [description, setDescription] = React.useState('Template optimized for my project docs');
  const [tone, setTone] = React.useState('technical');
  const [sectionsText, setSectionsText] = React.useState(DEFAULT_SECTIONS.join(', '));
  const [markdown, setMarkdown] = React.useState(
    '# {{projectName}}\n\n{{projectDescription}}\n\n## Overview\nBuilt with {{language}} in a {{tone}} tone.\n',
  );

  const versionsQuery = useTemplateVersions(selectedId);
  const previewMutation = useTemplatePreview();
  const createMutation = useCreateTemplate();
  const createVersionMutation = useCreateTemplateVersion(selectedId ?? '');

  const selectedTemplate = React.useMemo(
    () => templates?.find((template) => template.id === selectedId) ?? null,
    [templates, selectedId],
  );

  const sections = React.useMemo(
    () => sectionsText.split(',').map((item) => item.trim()).filter(Boolean),
    [sectionsText],
  );

  React.useEffect(() => {
    if (!selectedTemplate) return;
    setName(selectedTemplate.name);
    setTemplateKey(selectedTemplate.templateKey);
    setDescription(selectedTemplate.description ?? '');
    setTone(selectedTemplate.defaultTone ?? 'technical');
    setSectionsText((selectedTemplate.sections ?? []).join(', '));
    setMarkdown(selectedTemplate.templateMarkdown ?? '');
  }, [selectedTemplate]);

  const handlePreview = async () => {
    const templateId = selectedTemplate?.id;
    if (!templateId) return;
    await previewMutation.mutateAsync({
      templateId: Number(templateId),
      projectName: 'Auto-Doc',
      projectDescription: 'Automatic README generation platform',
      language: 'TypeScript',
      tone,
      includedSections: sections,
    });
  };

  const handleCreateCustom = async () => {
    await createMutation.mutateAsync({
      templateKey,
      name,
      description,
      defaultTone: tone,
      sections,
      templateMarkdown: markdown,
    });
  };

  const handleSaveVersion = async () => {
    if (!selectedId) return;
    await createVersionMutation.mutateAsync({
      name,
      description,
      defaultTone: tone,
      sections,
      templateMarkdown: markdown,
    });
  };

  return (
    <div className="grid gap-4 lg:grid-cols-[360px_minmax(0,1fr)]">
      <section className="rounded-xl border border-gray-200 dark:border-[#1e293b] bg-white dark:bg-[#071022] p-4">
        <h2 className="text-lg font-semibold mb-3">Template Management</h2>

        <div className="space-y-3">
          <div>
            <label className="text-sm font-medium">Choose template</label>
            <select
              value={selectedId ?? ''}
              onChange={(event) => setSelectedId(event.target.value || null)}
              className="mt-1 w-full border rounded px-3 py-2 bg-white dark:bg-[#0b1220]"
            >
              <option value="">Select template</option>
              {(templates ?? []).map((template) => (
                <option key={template.id} value={template.id}>
                  {template.name} {template.builtIn ? '(built-in)' : '(custom)'} v{template.versionNumber}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="text-sm font-medium">Template key</label>
            <input value={templateKey} onChange={(event) => setTemplateKey(event.target.value)} className="mt-1 w-full border rounded px-3 py-2 bg-white dark:bg-[#0b1220]" />
          </div>

          <div>
            <label className="text-sm font-medium">Name</label>
            <input value={name} onChange={(event) => setName(event.target.value)} className="mt-1 w-full border rounded px-3 py-2 bg-white dark:bg-[#0b1220]" />
          </div>

          <div>
            <label className="text-sm font-medium">Description</label>
            <textarea value={description} onChange={(event) => setDescription(event.target.value)} rows={3} className="mt-1 w-full border rounded px-3 py-2 bg-white dark:bg-[#0b1220]" />
          </div>

          <div>
            <label className="text-sm font-medium">Tone/style</label>
            <select value={tone} onChange={(event) => setTone(event.target.value)} className="mt-1 w-full border rounded px-3 py-2 bg-white dark:bg-[#0b1220]">
              {TONES.map((entry) => (
                <option key={entry} value={entry}>{entry}</option>
              ))}
            </select>
          </div>

          <div>
            <label className="text-sm font-medium">Included sections (comma-separated)</label>
            <input value={sectionsText} onChange={(event) => setSectionsText(event.target.value)} className="mt-1 w-full border rounded px-3 py-2 bg-white dark:bg-[#0b1220]" />
          </div>

          <div>
            <label className="text-sm font-medium">Template markdown</label>
            <textarea value={markdown} onChange={(event) => setMarkdown(event.target.value)} rows={12} className="mt-1 w-full border rounded px-3 py-2 font-mono text-xs bg-white dark:bg-[#0b1220]" />
          </div>

          <div className="flex flex-wrap gap-2">
            <button
              type="button"
              className="px-3 py-2 text-sm rounded bg-blue-600 text-white hover:bg-blue-700"
              onClick={handlePreview}
              disabled={!selectedId || previewMutation.isPending}
            >
              Preview
            </button>
            <button
              type="button"
              className="px-3 py-2 text-sm rounded bg-emerald-600 text-white hover:bg-emerald-700"
              onClick={handleCreateCustom}
              disabled={createMutation.isPending}
            >
              Save as custom template
            </button>
            <button
              type="button"
              className="px-3 py-2 text-sm rounded bg-amber-600 text-white hover:bg-amber-700"
              onClick={handleSaveVersion}
              disabled={!selectedId || createVersionMutation.isPending}
            >
              Save new version
            </button>
          </div>
        </div>

        <div className="mt-4 text-xs text-gray-500 dark:text-gray-400">
          {isLoading ? 'Loading templates...' : `${templates?.length ?? 0} templates available`}
        </div>
        {!!selectedId && (
          <div className="mt-2 text-xs text-gray-500 dark:text-gray-400">
            Versions: {versionsQuery.data?.map((item) => `v${item.versionNumber}`).join(', ') || 'none'}
          </div>
        )}
      </section>

      <section>
        <ReadmePreview
          markdown={previewMutation.data?.previewMarkdown ?? markdown}
          metadata={{ generationMethod: 'manual', lastEditedAt: new Date().toISOString() }}
          className="min-h-[640px]"
        />
      </section>
    </div>
  );
};

export default TemplateManager;
