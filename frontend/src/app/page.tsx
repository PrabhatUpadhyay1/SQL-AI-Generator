import type { Metadata } from 'next';
import { ChatContainer } from '@/components/ChatContainer';
import './globals.css';

export const metadata: Metadata = {
  title: 'SQL AI Generator',
  description: 'Convert natural language to SQL queries using AI',
};

export default function Home() {
  return (
    <main className="min-h-screen">
      <ChatContainer />
    </main>
  );
}
