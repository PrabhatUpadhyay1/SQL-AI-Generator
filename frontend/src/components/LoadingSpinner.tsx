'use client';

import React from 'react';
import { Loader } from 'lucide-react';

export const LoadingSpinner: React.FC = () => {
  return (
    <div className="flex items-center justify-center py-8">
      <Loader className="animate-spin text-blue-500" size={32} />
      <span className="ml-3 text-gray-600 font-medium">Processing your query...</span>
    </div>
  );
};
