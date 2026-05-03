# SQL AI Generator - File Structure & Reference

## Project Root

```
sql-ai-generator/
├── README.md                          Project overview & features
├── SETUP.md                          Complete setup & deployment guide
├── DEVELOPER-GUIDE.md                Developer quick reference
├── API-TESTING.md                    API testing guide
├── DEPLOYMENT-CHECKLIST.md           Deployment verification checklist
├── setup.sh                          Automated setup script (Linux/Mac)
├── setup.bat                         Automated setup script (Windows)
├── test-api.sh                       API testing script (Linux/Mac)
├── test-api.bat                      API testing script (Windows)
├── docker-compose.full.yml           Complete Docker Compose stack
│
├── backend/                          Spring Boot Backend (Java)
│   ├── pom.xml                       Maven dependencies
│   ├── Dockerfile                    Docker image definition
│   ├── .env.example                  Environment variables template
│   ├── .gitignore                    Git ignore rules
│   ├── README.md                     Backend documentation
│   ├── docker-compose.yml            Backend-only Docker Compose
│   ├── sql/
│   │   └── init-db.sql              PostgreSQL schema & seed data
│   └── src/main/
│       ├── java/com/example/
│       │   ├── SqlAiGeneratorApplication.java        Main application class
│       │   ├── controller/
│       │   │   └── AskController.java               REST endpoints (POST /ask, GET /health)
│       │   ├── service/
│       │   │   ├── AskService.java                 Main orchestration (question → SQL → execution)
│       │   │   ├── OllamaService.java              Ollama API integration
│       │   │   └── DatabaseService.java            Query execution with timeout
│       │   ├── validator/
│       │   │   ├── SqlValidator.java               SQL security validation
│       │   │   └── SqlValidationResult.java        Validation result DTO
│       │   ├── config/
│       │   │   ├── CorsConfig.java                CORS configuration
│       │   │   ├── OllamaProperties.java          Ollama configuration properties
│       │   │   ├── QueryProperties.java           Query configuration properties
│       │   │   └── WebClientConfig.java           WebClient configuration for HTTP calls
│       │   └── dto/
│       │       ├── AskRequest.java                Request DTO for /api/ask
│       │       ├── AskResponse.java               Response DTO for /api/ask
│       │       └── ollama/
│       │           ├── OllamaRequest.java         Ollama API request
│       │           └── OllamaResponse.java        Ollama API response
│       └── resources/
│           └── application.properties             Spring Boot configuration
│
├── frontend/                         Next.js Frontend (TypeScript)
│   ├── package.json                 NPM dependencies & scripts
│   ├── tsconfig.json                TypeScript configuration
│   ├── next.config.js               Next.js configuration
│   ├── tailwind.config.ts           Tailwind CSS configuration
│   ├── postcss.config.js            PostCSS configuration
│   ├── Dockerfile                   Docker image definition
│   ├── .env.example                 Environment variables template
│   ├── .env.local.example           Local environment template
│   ├── .gitignore                   Git ignore rules
│   ├── .eslintrc.json               ESLint configuration
│   ├── README.md                    Frontend documentation
│   └── src/
│       ├── app/
│       │   ├── layout.tsx           Root layout (HTML structure)
│       │   ├── page.tsx             Home page (main entry point)
│       │   └── globals.css          Global styles (Tailwind base)
│       ├── components/
│       │   ├── ChatContainer.tsx    Main chat interface container
│       │   ├── Message.tsx          Individual message component
│       │   ├── QueryInput.tsx       User input textarea with send button
│       │   ├── ResultTable.tsx      Dynamic SQL results table
│       │   ├── SqlPreview.tsx       SQL syntax highlighting & copy button
│       │   ├── LoadingSpinner.tsx   Loading state component
│       │   └── ErrorMessage.tsx     Error display component
│       └── lib/
│           └── api.ts              Axios client & API methods
```

## Key Files by Purpose

### Backend Core Logic

| File | Purpose |
|------|---------|
| `AskController.java` | HTTP endpoints: `POST /api/ask`, `GET /api/ask/health` |
| `AskService.java` | Orchestrates: generate SQL → validate → execute → handle errors |
| `OllamaService.java` | Calls Ollama API, builds prompts, extracts SQL from response |
| `SqlValidator.java` | Security: blocks unsafe keywords, enforces LIMIT, validates SELECT |
| `DatabaseService.java` | JDBC execution with timeout protection |

### Frontend Components

| File | Purpose |
|------|---------|
| `ChatContainer.tsx` | Main UI: manages messages, loading, API calls |
| `Message.tsx` | Renders individual chat messages with SQL/results |
| `QueryInput.tsx` | User input field with auto-resize & keyboard shortcuts |
| `ResultTable.tsx` | Dynamic table rendering for SQL results |
| `SqlPreview.tsx` | Shows generated SQL with syntax highlighting |

### Configuration Files

| File | Purpose |
|------|---------|
| `application.properties` | Backend configuration (DB, Ollama, timeouts, logging) |
| `.env.local` | Frontend API URL |
| `docker-compose.full.yml` | Complete stack: PostgreSQL, Ollama, Backend, Frontend |
| `pom.xml` | Backend dependencies (Spring Boot, WebClient, JDBC, PostgreSQL) |
| `package.json` | Frontend dependencies (Next.js, React, Tailwind, Axios) |

### Database

| File | Purpose |
|------|---------|
| `init-db.sql` | PostgreSQL schema (users, orders tables) + seed data |

## File Purposes Summary

### Documentation Files

| File | Description |
|------|-------------|
| `README.md` | Project overview, features, quick start |
| `SETUP.md` | Detailed setup, deployment, troubleshooting |
| `DEVELOPER-GUIDE.md` | Quick reference for developers |
| `API-TESTING.md` | API endpoints, curl examples, testing guide |
| `DEPLOYMENT-CHECKLIST.md` | Pre-deployment verification checklist |

### Automation Scripts

| File | Purpose |
|------|---------|
| `setup.sh` | Auto-setup with Docker (Linux/Mac) |
| `setup.bat` | Auto-setup with Docker (Windows) |
| `test-api.sh` | Test API with sample queries (Linux/Mac) |
| `test-api.bat` | Test API with sample queries (Windows) |

### Configuration Templates

| File | Purpose |
|------|---------|
| `backend/.env.example` | Backend environment variables template |
| `backend/.gitignore` | Git ignore rules for backend |
| `frontend/.env.example` | Frontend environment variables template |
| `frontend/.env.local.example` | Local frontend environment template |
| `frontend/.gitignore` | Git ignore rules for frontend |

### Docker & Deployment

| File | Purpose |
|------|---------|
| `docker-compose.full.yml` | Orchestrate all services (PostgreSQL, Ollama, Backend, Frontend) |
| `backend/Dockerfile` | Multi-stage build for Spring Boot |
| `frontend/Dockerfile` | Multi-stage build for Next.js |
| `backend/docker-compose.yml` | Backend + PostgreSQL only |

## Data Flow

### Request Flow
```
1. User types question in ChatContainer
2. QueryInput component triggers onSubmit
3. ChatContainer calls api.askQuestion()
4. Axios POST to backend: /api/ask
5. AskController receives request
6. AskService orchestrates:
   - OllamaService generates SQL
   - SqlValidator validates SQL
   - DatabaseService executes query
7. Response sent back to frontend
8. ChatContainer displays Message with SQL preview & results table
```

### Backend Processing
```
POST /api/ask
├─ AskController.ask()
│  └─ AskService.ask()
│     ├─ OllamaService.generateSql()
│     │  └─ Call: POST http://localhost:11434/api/generate
│     ├─ SqlValidator.validate()
│     │  └─ Check keywords, add LIMIT
│     ├─ DatabaseService.executeQuery()
│     │  └─ JDBC: SELECT query with 5s timeout
│     └─ Return AskResponse (sql, data)
└─ Response: 200 OK with JSON
```

## Configuration Hierarchy

1. **Environment Variables** (.env files)
2. **application.properties** (backend configuration)
3. **Hardcoded Defaults** (in code)

Backend loads from: `application.properties` → Docker env vars → defaults

Frontend loads from: `.env.local` → `NEXT_PUBLIC_*` → defaults

## Dependencies

### Backend (Maven - pom.xml)
- Spring Boot 3.2.0
- Spring Web
- Spring Data JDBC
- WebFlux (WebClient)
- PostgreSQL Driver
- Lombok
- Jackson

### Frontend (npm - package.json)
- Next.js 14
- React 18
- TypeScript 5
- Tailwind CSS 3
- Axios
- Lucide React (icons)

## Database Schema

```sql
users (10 rows)
├─ id: SERIAL PRIMARY KEY
├─ name: VARCHAR(255)
├─ email: VARCHAR(255) UNIQUE
└─ created_at: TIMESTAMP DEFAULT NOW()

orders (10 rows)
├─ id: SERIAL PRIMARY KEY
├─ user_id: INTEGER FK → users(id)
├─ amount: DECIMAL(10,2)
└─ created_at: TIMESTAMP DEFAULT NOW()
```

## Security Implementation

- **Input Validation:** SqlValidator blocks unsafe keywords
- **Query Timeout:** 5 seconds configurable
- **LIMIT Enforcement:** Auto-adds LIMIT 100
- **Read-Only DB:** Connection string uses read-only user (configurable)
- **CORS:** Whitelist-based access control
- **Error Handling:** Graceful error responses, no stack traces exposed

## Performance Characteristics

- **SQL Generation:** 1-3 seconds (Ollama inference)
- **Query Execution:** < 500ms (typically)
- **API Response:** 1-3 seconds total
- **Frontend Load:** < 2 seconds
- **Database:** PostgreSQL 16 with indexes

## Extensibility Points

1. **New API endpoint:** Add method to `AskController.java`
2. **New validation rule:** Modify `SqlValidator.validate()`
3. **New UI component:** Create in `frontend/src/components/`
4. **New database table:** Update `init-db.sql` and AI prompt
5. **New AI model:** Change `ollama.model` in `application.properties`
6. **Authentication:** Add Spring Security to backend
7. **Caching:** Add Redis to Docker Compose + Spring Cache

## Testing Strategies

| Type | Location | Command |
|------|----------|---------|
| Health Check | `/api/ask/health` | `curl http://localhost:8080/api/ask/health` |
| Sample Query | `/api/ask` | See `API-TESTING.md` |
| Full Stack | All services | `./test-api.sh` |

---

**Last Updated:** Generated with complete project implementation
**Total Files:** 50+ (including configuration, documentation, and code)
