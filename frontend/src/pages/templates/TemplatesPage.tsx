import React from 'react';
import TemplateManager from '../../components/features/templates/TemplateManager';

export const TemplatesPage: React.FC = () => {
  return (
    <div className="min-h-screen p-4 md:p-6 lg:p-8 bg-gray-50 dark:bg-[#071022]">
      <div className="mb-4">
        <h1 className="text-2xl font-semibold">README Templates</h1>
        <p className="text-sm text-gray-500 dark:text-gray-400">
          Manage built-in and custom templates, configure sections/tone, and preview before generation.
        </p>
      </div>
      <TemplateManager />
    </div>
  );
};

export default TemplatesPage;
