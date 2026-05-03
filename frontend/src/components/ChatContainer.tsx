'use client';

import React, { useState, useRef, useEffect } from 'react';
import { Message } from './Message';
import { QueryInput } from './QueryInput';
import { LoadingSpinner } from './LoadingSpinner';
import { askQuestion, AskResponse } from '@/lib/api';

interface ChatMessage {
  type: 'user' | 'assistant';
  content: string;
  sql?: string;
  data?: Array<Record<string, any>>;
  error?: string;
}

export const ChatContainer: React.FC = () => {
  const [messages, setMessages] = useState<ChatMessage[]>([
    {
      type: 'assistant',
      content:
        'Hello! I can help you query the database using natural language. Try asking something like "Show all users" or "Get orders placed in the last 7 days".',
    },
  ]);
  const [isLoading, setIsLoading] = useState(false);
  const messagesEndRef = useRef<HTMLDivElement>(null);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  const handleSubmit = async (question: string) => {
    // Add user message
    setMessages((prev) => [...prev, { type: 'user', content: question }]);
    setIsLoading(true);

    try {
      const response: AskResponse = await askQuestion(question);

      if (response.success && response.data) {
        setMessages((prev) => [
          ...prev,
          {
            type: 'assistant',
            content: `Here are the results from your query:`,
            sql: response.sql,
            data: response.data,
          },
        ]);
      } else {
        setMessages((prev) => [
          ...prev,
          {
            type: 'assistant',
            content: 'I encountered an error while processing your query.',
            error: response.error || 'Unknown error',
          },
        ]);
      }
    } catch (error) {
      const errorMessage = error instanceof Error ? error.message : 'An unexpected error occurred';
      setMessages((prev) => [
        ...prev,
        {
          type: 'assistant',
          content: 'I encountered an error while processing your query.',
          error: errorMessage,
        },
      ]);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="flex flex-col h-screen max-h-screen bg-gradient-to-br from-blue-50 to-gray-100">
      {/* Header */}
      <header className="bg-white border-b border-gray-200 shadow-sm px-6 py-4">
        <div className="max-w-4xl mx-auto">
          <h1 className="text-2xl font-bold text-gray-900">SQL AI Generator</h1>
          <p className="text-sm text-gray-600 mt-1">
            Ask questions in English, get SQL queries and results
          </p>
        </div>
      </header>

      {/* Messages Container */}
      <div className="flex-1 overflow-y-auto px-6 py-6">
        <div className="max-w-4xl mx-auto">
          {messages.map((msg, idx) => (
            <Message key={idx} {...msg} />
          ))}
          {isLoading && <LoadingSpinner />}
          <div ref={messagesEndRef} />
        </div>
      </div>

      {/* Input Container */}
      <div className="border-t border-gray-200 bg-white px-6 py-4">
        <div className="max-w-4xl mx-auto">
          <QueryInput onSubmit={handleSubmit} isLoading={isLoading} />
        </div>
      </div>
    </div>
  );
};
