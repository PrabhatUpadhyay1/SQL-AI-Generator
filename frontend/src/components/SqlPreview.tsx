'use client';

import React from 'react';
import { Copy, Check } from 'lucide-react';

interface SqlPreviewProps {
  sql: string;
}

export const SqlPreview: React.FC<SqlPreviewProps> = ({ sql }) => {
  const [copied, setCopied] = React.useState(false);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(sql);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    } catch (err) {
      console.error('Failed to copy:', err);
    }
  };

  return (
    <div className="mt-4 p-4 bg-gray-900 rounded-lg border border-gray-700">
      <div className="flex items-center justify-between mb-3">
        <h4 className="text-sm font-semibold text-gray-300">Generated SQL</h4>
        <button
          onClick={handleCopy}
          className="flex items-center gap-2 px-3 py-1 bg-gray-800 hover:bg-gray-700 text-gray-300 text-xs rounded transition-colors"
        >
          {copied ? (
            <>
              <Check size={14} />
              Copied
            </>
          ) : (
            <>
              <Copy size={14} />
              Copy
            </>
          )}
        </button>
      </div>
      <pre className="text-green-400 text-xs overflow-x-auto p-3 bg-black rounded border border-gray-700 font-mono">
        <code>{sql}</code>
      </pre>
    </div>
  );
};
