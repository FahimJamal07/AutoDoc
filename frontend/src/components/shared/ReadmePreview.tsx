import React, { useMemo, useState } from 'react';
import ReactMarkdown from 'react-markdown';
import rehypeRaw from 'rehype-raw';
import rehypeHighlight from 'rehype-highlight';
import remarkGfm from 'remark-gfm';

export interface ReadmePreviewMetadata {
  generatedAt?: string;
  generationMethod?: 'auto' | 'manual';
  lastEditedAt?: string;
}

export interface ReadmePreviewProps {
  markdown: string;
  metadata?: ReadmePreviewMetadata;
  className?: string;
  showTableOfContents?: boolean;
  collapsibleSections?: boolean;
}

type HeadingItem = { id: string; label: string; level: number };

type MarkdownBlock = {
  id: string;
  title?: string;
  headingLevel?: number;
  content: string;
};

const slugify = (value: string) =>
  value
    .toLowerCase()
    .trim()
    .replace(/[^a-z0-9\s-]/g, '')
    .replace(/\s+/g, '-')
    .replace(/-+/g, '-');

const parseHeadings = (markdown: string): HeadingItem[] => {
  const headings: HeadingItem[] = [];
  markdown.split(/\r?\n/).forEach((line) => {
    const match = /^(#{1,6})\s+(.+)$/.exec(line);
    if (!match) return;
    const level = match[1].length;
    const label = match[2].replace(/\s+#+\s*$/, '').trim();
    headings.push({ id: slugify(label), label, level });
  });
  return headings;
};

const splitIntoBlocks = (markdown: string): MarkdownBlock[] => {
  const lines = markdown.split(/\r?\n/);
  const blocks: MarkdownBlock[] = [];
  let current: MarkdownBlock | null = null;

  lines.forEach((line) => {
    const match = /^(#{2,3})\s+(.+)$/.exec(line);
    if (match) {
      if (current) blocks.push(current);
      const title = match[2].replace(/\s+#+\s*$/, '').trim();
      current = { id: slugify(title), title, headingLevel: match[1].length, content: `${line}\n` };
      return;
    }

    if (!current) {
      current = { id: 'intro', content: `${line}\n` };
      return;
    }

    current.content += `${line}\n`;
  });

  if (current) blocks.push(current);
  return blocks.filter((block) => block.content.trim().length > 0);
};

function CodeBlock({ inline, className, children, ...props }: any) {
  const [copied, setCopied] = useState(false);
  const code = String(children ?? '').replace(/\n$/, '');
  const match = /language-(\w+)/.exec(className || '');

  if (inline) {
    return (
      <code className="rounded bg-gray-100 dark:bg-[#0b1220] px-1.5 py-0.5 text-[0.875em] text-blue-700 dark:text-blue-300" {...props}>
        {children}
      </code>
    );
  }

  return (
    <div className="relative my-4 rounded-lg border border-gray-200 dark:border-[#1e293b] bg-[#0b1020] text-gray-100 overflow-hidden">
      <div className="flex items-center justify-between border-b border-white/10 px-3 py-2 text-xs text-gray-300">
        <span>{match?.[1] ?? 'code'}</span>
        <button
          type="button"
          className="rounded bg-white/10 px-2 py-1 hover:bg-white/20 transition"
          onClick={async () => {
            await navigator.clipboard.writeText(code);
            setCopied(true);
            window.setTimeout(() => setCopied(false), 1500);
          }}
        >
          {copied ? 'Copied' : 'Copy'}
        </button>
      </div>
      <pre className="overflow-x-auto p-4 text-sm leading-6">
        <code className={className} {...props}>
          {children}
        </code>
      </pre>
    </div>
  );
}

function Link({ href = '', children, ...props }: any) {
  const isExternal = /^https?:\/\//.test(href);
  return (
    <a
      href={href}
      {...props}
      target={isExternal ? '_blank' : undefined}
      rel={isExternal ? 'noreferrer noopener' : undefined}
      className="text-blue-600 hover:text-blue-700 underline underline-offset-2 decoration-blue-300 hover:decoration-blue-500"
    >
      {children}
    </a>
  );
}

function Heading({ level, children, ...props }: any) {
  const text = Array.isArray(children) ? children.join('') : String(children ?? '');
  const slug = slugify(text);
  const Tag = `h${level}` as keyof JSX.IntrinsicElements;

  return (
    <Tag id={slug} {...props} className="scroll-mt-24">
      {children}
    </Tag>
  );
}

const markdownComponents = {
  code: CodeBlock,
  a: Link,
  h1: (props: any) => <Heading level={1} {...props} />,
  h2: (props: any) => <Heading level={2} {...props} />,
  h3: (props: any) => <Heading level={3} {...props} />,
  h4: (props: any) => <Heading level={4} {...props} />,
  h5: (props: any) => <Heading level={5} {...props} />,
  h6: (props: any) => <Heading level={6} {...props} />,
};

export const ReadmePreview: React.FC<ReadmePreviewProps> = ({
  markdown,
  metadata,
  className,
  showTableOfContents = true,
  collapsibleSections = true,
}) => {
  const headings = useMemo(() => parseHeadings(markdown), [markdown]);
  const sections = useMemo(() => splitIntoBlocks(markdown), [markdown]);

  return (
    <div className={['rounded-xl border border-gray-200 dark:border-[#1e293b] bg-white dark:bg-[#071022] shadow-sm', className].filter(Boolean).join(' ')}>
      <div className="border-b border-gray-200 dark:border-[#1e293b] px-4 py-3">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div>
            <h3 className="text-base font-semibold text-gray-900 dark:text-gray-100">README Preview</h3>
            <p className="text-xs text-gray-500 dark:text-gray-400">Responsive, reusable markdown preview</p>
          </div>
          {metadata ? (
            <div className="flex flex-wrap gap-3 text-xs text-gray-500 dark:text-gray-400">
              {metadata.generatedAt ? <span>Generated: {new Date(metadata.generatedAt).toLocaleString()}</span> : null}
              {metadata.generationMethod ? <span>Method: {metadata.generationMethod}</span> : null}
              {metadata.lastEditedAt ? <span>Edited: {new Date(metadata.lastEditedAt).toLocaleString()}</span> : null}
            </div>
          ) : null}
        </div>
      </div>

      <div className="grid gap-0 lg:grid-cols-[220px_minmax(0,1fr)]">
        {showTableOfContents && headings.length > 0 ? (
          <aside className="border-b lg:border-b-0 lg:border-r border-gray-200 dark:border-[#1e293b] bg-gray-50 dark:bg-[#0b1220] px-4 py-4">
            <div className="mb-3 text-xs font-semibold uppercase tracking-wide text-gray-500 dark:text-gray-400">Contents</div>
            <nav aria-label="Table of contents" className="space-y-1">
              {headings.map((heading) => (
                <a
                  key={`${heading.id}-${heading.level}`}
                  href={`#${heading.id}`}
                  className={`block rounded px-2 py-1 text-sm text-gray-600 dark:text-gray-300 hover:bg-white dark:hover:bg-[#111827] ${
                    heading.level >= 3 ? 'pl-4 text-sm' : 'font-medium'
                  }`}
                >
                  {heading.label}
                </a>
              ))}
            </nav>
          </aside>
        ) : null}

        <div className="min-w-0 px-4 py-5 md:px-6">
          <article className="prose prose-slate max-w-none dark:prose-invert prose-headings:scroll-mt-24 prose-img:rounded-lg prose-img:shadow-sm prose-pre:p-0 prose-a:transition-colors prose-table:block prose-table:overflow-x-auto prose-th:bg-gray-50 dark:prose-th:bg-[#0b1220] prose-th:px-3 prose-th:py-2 prose-th:text-left prose-td:px-3 prose-td:py-2">
            {collapsibleSections && sections.length > 1 ? (
              sections.map((section) => (
                <details key={section.id} open className="group mb-4 rounded-lg border border-gray-200 dark:border-[#1e293b] bg-white dark:bg-[#0b1220]">
                  <summary className="cursor-pointer list-none px-4 py-3 text-base font-semibold text-gray-900 dark:text-gray-100">
                    {section.title ?? 'Overview'}
                  </summary>
                  <div className="px-4 pb-4">
                    <ReactMarkdown
                      remarkPlugins={[remarkGfm]}
                      rehypePlugins={[rehypeRaw, rehypeHighlight]}
                      components={markdownComponents}
                    >
                      {section.content}
                    </ReactMarkdown>
                  </div>
                </details>
              ))
            ) : (
              <ReactMarkdown
                remarkPlugins={[remarkGfm]}
                rehypePlugins={[rehypeRaw, rehypeHighlight]}
                components={markdownComponents}
              >
                {markdown}
              </ReactMarkdown>
            )}
          </article>
        </div>
      </div>
    </div>
  );
};
