'use client';

import React from 'react';
import { User, Bot } from 'lucide-react';
import { SqlPreview } from './SqlPreview';
import { ResultTable } from './ResultTable';

interface MessageProps {
  type: 'user' | 'assistant';
  content: string;
  sql?: string;
  data?: Array<Record<string, any>>;
  error?: string;
}

export const Message: React.FC<MessageProps> = ({ type, content, sql, data, error }) => {
  const isUser = type === 'user';

  return (
    <div className={`flex gap-4 mb-4 ${isUser ? 'justify-end' : 'justify-start'}`}>
      <div className={`flex gap-3 max-w-2xl ${isUser ? 'flex-row-reverse' : ''}`}>
        {/* Avatar */}
        <div
          className={`flex-shrink-0 flex items-center justify-center w-8 h-8 rounded-full ${
            isUser
              ? 'bg-blue-500 text-white'
              : 'bg-gray-200 text-gray-700'
          }`}
        >
          {isUser ? <User size={18} /> : <Bot size={18} />}
        </div>

        {/* Message Content */}
        <div
          className={`${
            isUser
              ? 'bg-blue-500 text-white rounded-2xl rounded-tr-none'
              : 'bg-white text-gray-900 rounded-2xl rounded-tl-none shadow-sm'
          } p-4`}
        >
          <p className="text-sm leading-relaxed">{content}</p>

          {/* SQL Preview */}
          {sql && !isUser && <SqlPreview sql={sql} />}

          {/* Results Table */}
          {data && !isUser && <ResultTable data={data} sql={sql || ''} />}

          {/* Error Display */}
          {error && !isUser && (
            <div className="mt-4 p-3 bg-red-50 border border-red-200 rounded text-red-700 text-xs">
              {error}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
