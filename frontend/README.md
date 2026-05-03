# SQL AI Generator - Frontend

Next.js 14 UI for AI-powered SQL query generation and execution.

## Features

- ✨ Chat-style interface for natural language queries
- 🚀 Real-time SQL preview with syntax highlighting
- 📊 Interactive result tables with scroll and pagination
- ⚡ TypeScript for type safety
- 🎨 Tailwind CSS for beautiful UI
- 🔄 Error handling and loading states
- 📱 Responsive design
- 🔗 Seamless backend integration

## Architecture

```
src/
├── app/
│   ├── layout.tsx          # Root layout
│   ├── page.tsx            # Home page
│   └── globals.css         # Global styles
├── components/
│   ├── ChatContainer.tsx   # Main chat interface
│   ├── Message.tsx         # Message component
│   ├── QueryInput.tsx      # Input field
│   ├── ResultTable.tsx     # Results display
│   ├── SqlPreview.tsx      # SQL code preview
│   ├── LoadingSpinner.tsx  # Loading indicator
│   └── ErrorMessage.tsx    # Error display
└── lib/
    └── api.ts              # API client
```

## Prerequisites

- Node.js 18+ (LTS recommended)
- npm or yarn
- Backend API running (http://localhost:8080/api)

## Setup & Run

### 1. Install Dependencies

```bash
npm install
# or
yarn install
```

### 2. Environment Configuration

Create `.env.local`:

```bash
cp .env.example .env.local
```

Verify or update variables:

```env
NEXT_PUBLIC_API_URL=http://localhost:8080/api
```

### 3. Start Development Server

```bash
npm run dev
# or
yarn dev
```

Frontend starts on http://localhost:3000

### 4. Build for Production

```bash
npm run build
npm start
```

## Component Overview

### ChatContainer
Main orchestration component that manages:
- Message history
- API calls to backend
- Loading states
- Error handling
- Auto-scrolling to latest messages

### Message
Displays individual chat messages with:
- User vs. assistant differentiation
- SQL preview for generated queries
- Result tables for query results
- Error display when queries fail

### QueryInput
User input component with:
- Auto-expanding textarea
- Keyboard shortcuts (Enter to send, Shift+Enter for newline)
- Disabled state during loading
- Placeholder with example queries

### ResultTable
Displays query results with:
- Dynamic column detection
- Horizontal scrolling for wide tables
- NULL value indicators
- Row count display
- JSON object rendering

### SqlPreview
Shows generated SQL with:
- Syntax highlighting
- Copy-to-clipboard button
- Code block formatting

## API Integration

### Health Check
```typescript
const isHealthy = await checkHealth();
```

### Ask Question
```typescript
const response = await askQuestion('Show all users');
// Returns: { sql, data, error, success }
```

## Styling

The project uses Tailwind CSS with custom configuration:

```typescript
// tailwind.config.ts
theme: {
  extend: {
    colors: {
      primary: '#3b82f6',    // Blue
      secondary: '#1f2937',  // Dark gray
    },
  },
}
```

Global styles in `globals.css`:
- Gradient background
- Custom scrollbar styling
- Base typography settings

## Error Handling

The app handles several error scenarios:

1. **Network Errors**: Connection failures to backend
2. **API Errors**: Backend returns error response
3. **Invalid Input**: Empty or invalid questions
4. **Query Errors**: SQL validation or execution failures

Errors are displayed in the chat with:
- User-friendly messages
- Error details
- Recovery suggestions

## Performance Optimizations

- Client-side components with `'use client'` directive
- Optimized re-renders with React hooks
- Lazy-loaded table rendering
- Textarea auto-resize to prevent layout shift
- Smooth scrolling behavior

## Keyboard Shortcuts

| Shortcut | Action |
|----------|--------|
| Enter | Send query |
| Shift+Enter | New line in textarea |
| Ctrl+C | Copy SQL query |

## Troubleshooting

### API Connection Error
```
Error: Failed to connect to http://localhost:8080/api
```

**Solution:**
- Verify backend is running: `curl http://localhost:8080/api/ask/health`
- Update `NEXT_PUBLIC_API_URL` in `.env.local`
- Check firewall settings

### TypeError: Cannot read property 'map' of undefined
- Backend returned empty/invalid response
- Check browser console for full error
- Verify SQL query executed successfully

### Slow Query Results
- Increase backend query timeout
- Optimize database queries
- Check PostgreSQL performance

## Development Tips

### Add New Component
```typescript
// components/MyComponent.tsx
'use client';

import React from 'react';

export const MyComponent: React.FC = () => {
  return <div>Component</div>;
};
```

### Call Backend API
```typescript
import { askQuestion } from '@/lib/api';

const response = await askQuestion('Your question here');
```

### Style with Tailwind
```tsx
<div className="flex gap-4 p-4 bg-blue-500 rounded-lg">
  <h1 className="text-lg font-bold text-white">Title</h1>
</div>
```

## Next Steps

1. Integrate with backend (already done ✓)
2. Add query history persistence (localStorage)
3. Add dark mode toggle
4. Add export results (CSV/JSON)
5. Add keyboard shortcuts UI
6. Add query templates/suggestions
7. Add user authentication
8. Deploy to Vercel

## Production Deployment

### Vercel (Recommended)

```bash
npm install -g vercel
vercel
```

Set environment variable in Vercel dashboard:
```
NEXT_PUBLIC_API_URL=https://your-backend-api.com/api
```

### Docker

```dockerfile
FROM node:18-alpine
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build
EXPOSE 3000
CMD ["npm", "start"]
```

```bash
docker build -t sql-ai-ui .
docker run -p 3000:3000 -e NEXT_PUBLIC_API_URL=http://backend:8080/api sql-ai-ui
```

### Self-hosted

```bash
npm run build
npm start
# Access at http://your-server:3000
```

## Performance Metrics

Target metrics:
- First Contentful Paint (FCP): < 1s
- Largest Contentful Paint (LCP): < 2.5s
- Cumulative Layout Shift (CLS): < 0.1

Monitor with Lighthouse:
```bash
npm install -g lighthouse
lighthouse http://localhost:3000
```

## Support

For issues:
1. Check browser console (F12)
2. Check network tab for API calls
3. Verify backend is running
4. Check backend logs for errors
