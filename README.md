# SQL AI Generator

🚀 **Complete AI-Powered System for Converting Natural Language to SQL Queries**

Convert natural language questions into SQL queries, execute them safely on a database, and display results in a beautiful UI - all powered by local AI (Ollama).

## ✨ Features

- 🤖 **AI Query Generation** - Uses Ollama (llama3/deepseek-coder) to convert English to SQL
- 🔒 **Security First** - SELECT-only queries, unsafe keyword blocking, query timeout
- 💬 **Chat Interface** - Conversation-style UI with real-time results
- 📊 **Interactive Results** - Beautiful tables with scrolling and formatting
- ⚡ **Type Safe** - Full TypeScript support on frontend
- 🎨 **Modern UI** - Built with Next.js 14 and Tailwind CSS
- 🧪 **Production Ready** - Complete error handling, validation, and logging

## 🏗️ Tech Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| **Frontend** | Next.js 14, TypeScript, Tailwind CSS | Latest |
| **Backend** | Spring Boot, Java, Maven | 3.2.0 / 17+ |
| **Database** | PostgreSQL | 16 |
| **AI Engine** | Ollama | Local (llama3/deepseek-coder) |

## 📋 Quick Start

### Option 1: Docker Compose (Recommended)

```bash
# Clone or navigate to project
cd sql-ai-generator

# Start all services
docker-compose -f docker-compose.full.yml up -d

# Pull AI model (one-time)
docker exec ollama_service ollama pull llama3

# Access application
# Frontend:  http://localhost:3000
# Backend:   http://localhost:8080/api
# Ollama:    http://localhost:11434
```

### Option 2: Manual Setup

**Prerequisites:** Java 17+, Node.js 18+, Maven 3.8+, PostgreSQL 14+, Ollama

```bash
# 1. Database (PostgreSQL)
psql -U postgres -f backend/sql/init-db.sql

# 2. AI (Ollama) - in separate terminal
ollama serve
# In another terminal:
ollama pull llama3

# 3. Backend - in separate terminal
cd backend && mvn spring-boot:run

# 4. Frontend - in separate terminal
cd frontend && npm install && npm run dev

# Access: http://localhost:3000
```

## 📖 Usage Examples

### Example 1: Simple Query
```
User: "Show all users"
AI:   SELECT * FROM users LIMIT 100;
```

### Example 2: Complex Query
```
User: "Users who spent more than $500"
AI:   SELECT DISTINCT u.* FROM users u
      JOIN orders o ON u.id = o.user_id
      GROUP BY u.id
      HAVING SUM(o.amount) > 500
      LIMIT 100;
```

### Example 3: Date Filtering
```
User: "Users created this week"
AI:   SELECT * FROM users 
      WHERE created_at >= DATE_TRUNC('week', CURRENT_TIMESTAMP)
      LIMIT 100;
```

## 🗂️ Project Structure

```
sql-ai-generator/
├── backend/                          # Spring Boot REST API
│   ├── src/main/java/com/example/
│   │   ├── controller/               # REST endpoints
│   │   ├── service/                  # Business logic
│   │   ├── validator/                # SQL validation
│   │   ├── config/                   # Configuration
│   │   └── dto/                      # Data transfer objects
│   ├── sql/
│   │   └── init-db.sql              # Database schema & seed data
│   ├── pom.xml                       # Maven dependencies
│   ├── Dockerfile                    # Docker image
│   └── README.md                     # Backend documentation
│
├── frontend/                         # Next.js 14 UI
│   ├── src/
│   │   ├── app/                      # App Router pages
│   │   ├── components/               # React components
│   │   └── lib/                      # Utilities & API client
│   ├── package.json
│   ├── tailwind.config.ts
│   ├── Dockerfile                    # Docker image
│   └── README.md                     # Frontend documentation
│
├── docker-compose.full.yml           # Full stack orchestration
├── SETUP.md                          # Complete setup guide
└── README.md                         # This file
```

## 🔄 System Flow

```
1. User enters question in UI
   ↓
2. Frontend calls POST /api/ask
   ↓
3. Backend calls Ollama API
   ↓
4. Ollama generates SQL query
   ↓
5. Backend validates SQL (security checks)
   ↓
6. Backend executes query on PostgreSQL
   ↓
7. Backend returns SQL + results
   ↓
8. Frontend displays SQL preview + results table
```

## 🔐 Security Features

- ✅ **SELECT-Only**: Blocks DELETE, UPDATE, INSERT, DROP, ALTER, TRUNCATE
- ✅ **Query Timeout**: 5-second limit (configurable)
- ✅ **LIMIT Enforcement**: Automatically adds LIMIT 100
- ✅ **SQL Validation**: Pre-execution validation
- ✅ **Read-Only DB**: Uses read-only connection
- ✅ **CORS Protection**: Whitelist-based CORS configuration

## 📊 Database Schema

### users table
```sql
id (SERIAL PRIMARY KEY)
name (VARCHAR)
email (VARCHAR UNIQUE)
created_at (TIMESTAMP DEFAULT NOW())
```

### orders table
```sql
id (SERIAL PRIMARY KEY)
user_id (INTEGER, FOREIGN KEY)
amount (DECIMAL)
created_at (TIMESTAMP DEFAULT NOW())
```

## 🛠️ Development

### Backend Development

```bash
cd backend

# Build
mvn clean install

# Run with hot reload
mvn spring-boot:run

# Run tests
mvn test

# Build Docker image
docker build -t sql-ai-backend:latest .
```

### Frontend Development

```bash
cd frontend

# Install dependencies
npm install

# Development server (with hot reload)
npm run dev

# Build for production
npm run build

# Start production server
npm start

# Type checking
npm run type-check

# Build Docker image
docker build -t sql-ai-frontend:latest .
```

## 📝 API Documentation

### Health Check
```bash
GET /api/ask/health
Response: "System is healthy"
```

### Ask Question
```bash
POST /api/ask
Content-Type: application/json

Request:
{
  "question": "Show all users created today"
}

Response:
{
  "sql": "SELECT * FROM users WHERE DATE(created_at)=CURRENT_DATE LIMIT 100;",
  "data": [
    {"id": 1, "name": "Alice", "email": "alice@example.com", "created_at": "2024-01-15T00:00:00"}
  ],
  "success": true
}
```

## 🚀 Production Deployment

### Docker Compose
```bash
docker-compose -f docker-compose.full.yml up -d
```

### Kubernetes
See `SETUP.md` for Kubernetes manifests

### Cloud Deployment
- **Frontend**: Vercel, Netlify
- **Backend**: Railway, Render, Heroku
- **Database**: AWS RDS, Azure PostgreSQL
- **Ollama**: Self-hosted or custom integration

## 🐛 Troubleshooting

### Backend connection error
```bash
# Check backend health
curl http://localhost:8080/api/ask/health

# Check logs
docker logs -f sql_ai_backend  # if using Docker
# or
tail -f logs/application.log   # if running locally
```

### Ollama connection error
```bash
# Check Ollama status
curl http://localhost:11434/api/tags

# Restart Ollama
docker restart ollama_service
# or locally: restart the Ollama process
```

### Database connection error
```bash
# Check PostgreSQL
psql -U postgres -d sql_ai_db -c "SELECT 1;"

# Check containers
docker ps | grep postgres
```

See `SETUP.md` for more troubleshooting guides.

## 📚 Documentation

- **[Backend Documentation](./backend/README.md)** - Spring Boot API details
- **[Frontend Documentation](./frontend/README.md)** - Next.js UI guide
- **[Setup & Deployment Guide](./SETUP.md)** - Complete setup instructions

## 🎯 What's Included

✅ Complete Spring Boot backend with REST API
✅ Full Next.js 14 frontend with chat UI
✅ PostgreSQL schema with sample data
✅ SQL validator with security rules
✅ Ollama integration for AI query generation
✅ Error handling and retry logic
✅ Docker & Docker Compose setup
✅ Production-ready configuration
✅ Comprehensive documentation
✅ TypeScript support throughout

## 🔄 Core Components

### Backend
- **AskController**: REST endpoint handling
- **AskService**: Main orchestration logic
- **OllamaService**: AI integration
- **SqlValidator**: Security validation
- **DatabaseService**: Query execution
- **WebClientConfig**: HTTP client setup

### Frontend
- **ChatContainer**: Main UI component
- **Message**: Chat message display
- **QueryInput**: User input field
- **ResultTable**: Query results display
- **SqlPreview**: SQL code preview
- **API client**: Backend communication

## 🎨 UI Features

- Modern gradient design
- Responsive layout
- Real-time loading states
- Error messages with recovery options
- SQL syntax highlighting
- Copy-to-clipboard functionality
- Auto-expanding input field
- Smooth scrolling
- Keyboard shortcuts (Enter to send)

## ⚙️ Configuration

### Backend (`application.properties`)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/sql_ai_db
ollama.baseUrl=http://localhost:11434
ollama.model=llama3
query.timeout.seconds=5
```

### Frontend (`.env.local`)
```env
NEXT_PUBLIC_API_URL=http://localhost:8080/api
```

## 📊 Performance

- **API Latency**: 1-3 seconds (includes AI inference)
- **Query Execution**: < 500ms
- **Page Load**: < 2 seconds
- **Concurrent Users**: 10-20 (with standard VM)

## 🤝 Contributing

Contributions are welcome! 

Areas for enhancement:
- Query history & persistence
- Dark mode toggle
- Export results (CSV/JSON)
- Query templates
- User authentication
- Advanced query builder
- Performance optimization

## 📄 License

MIT License - Free to use and modify

## 🙋 Support

For issues or questions:
1. Check the troubleshooting section in `SETUP.md`
2. Review logs with `docker logs <container>`
3. Verify all services are running: `docker ps`
4. Ensure database is initialized: `psql -U postgres -d sql_ai_db`

## 🎓 Learning Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Next.js 14 Guide](https://nextjs.org/docs)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Ollama Documentation](https://ollama.ai)
- [TypeScript Handbook](https://www.typescriptlang.org/docs/)

---

**Built with ❤️ for full-stack engineers who want to harness AI for database queries.**

Start converting natural language to SQL queries today! 🚀
