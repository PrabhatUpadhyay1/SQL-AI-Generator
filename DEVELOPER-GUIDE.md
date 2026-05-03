# SQL AI Generator - Developer Quick Reference

## Project Overview

**Purpose:** Convert natural language questions to SQL queries using AI, execute them safely, and display results.

**Stack:** Next.js 14 (Frontend) + Spring Boot (Backend) + PostgreSQL + Ollama (Local LLM)

## Directory Map

```
sql-ai-generator/
├── backend/                      (Spring Boot - Java)
│   ├── src/main/java/com/example/
│   │   ├── SqlAiGeneratorApplication.java   Main entry point
│   │   ├── controller/AskController.java    REST endpoints
│   │   ├── service/
│   │   │   ├── AskService.java             Main orchestration
│   │   │   ├── OllamaService.java          AI integration
│   │   │   └── DatabaseService.java        Query execution
│   │   ├── validator/SqlValidator.java     Security validation
│   │   ├── config/                         Configuration classes
│   │   └── dto/                            Data transfer objects
│   ├── src/main/resources/
│   │   └── application.properties          Configuration
│   ├── sql/init-db.sql                     Database initialization
│   ├── pom.xml                             Dependencies
│   └── Dockerfile                          Docker image
│
├── frontend/                     (Next.js 14 - TypeScript)
│   ├── src/
│   │   ├── app/
│   │   │   ├── page.tsx                   Home page
│   │   │   ├── layout.tsx                 Root layout
│   │   │   └── globals.css                Global styles
│   │   ├── components/
│   │   │   ├── ChatContainer.tsx          Main container
│   │   │   ├── Message.tsx                Chat message
│   │   │   ├── QueryInput.tsx             User input
│   │   │   ├── ResultTable.tsx            Results display
│   │   │   ├── SqlPreview.tsx             SQL display
│   │   │   ├── LoadingSpinner.tsx         Loading state
│   │   │   └── ErrorMessage.tsx           Error display
│   │   └── lib/
│   │       └── api.ts                     API client
│   ├── package.json                        Dependencies
│   ├── tailwind.config.ts                  Tailwind config
│   └── Dockerfile                          Docker image
│
├── docker-compose.full.yml     Full stack orchestration
├── setup.sh / setup.bat        Quick start scripts
├── test-api.sh / test-api.bat  API testing scripts
├── README.md                   Project overview
├── SETUP.md                    Complete setup guide
└── API-TESTING.md             API testing guide
```

## Quick Commands

### Backend

```bash
cd backend

# Build
mvn clean install

# Run
mvn spring-boot:run

# Run specific port
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"

# Test
mvn test

# Docker build
docker build -t sql-ai-backend:latest .

# Check logs
docker logs sql_ai_backend
```

### Frontend

```bash
cd frontend

# Install
npm install

# Dev
npm run dev

# Build
npm run build

# Start production
npm start

# Type check
npm run type-check

# Docker build
docker build -t sql-ai-frontend:latest .
```

### Database

```bash
# Initialize
psql -U postgres -f backend/sql/init-db.sql

# Connect
psql -U postgres -d sql_ai_db

# Queries
SELECT * FROM users LIMIT 5;
SELECT * FROM orders LIMIT 5;

# Backup
pg_dump -U postgres sql_ai_db > backup.sql

# Restore
psql -U postgres sql_ai_db < backup.sql
```

### Ollama

```bash
# Start server
ollama serve

# List models
ollama list

# Pull model
ollama pull llama3
ollama pull deepseek-coder

# Check API
curl http://localhost:11434/api/tags

# Remove model
ollama rm llama3
```

### Docker Compose

```bash
# Start all
docker-compose -f docker-compose.full.yml up -d

# Stop all
docker-compose -f docker-compose.full.yml down

# Logs
docker-compose -f docker-compose.full.yml logs -f

# Status
docker-compose -f docker-compose.full.yml ps

# Restart service
docker-compose -f docker-compose.full.yml restart backend
```

## API Endpoints

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/api/ask/health` | Health check |
| POST | `/api/ask` | Ask question & get SQL + results |

### Request/Response

**POST /api/ask**

Request:
```json
{"question": "Show all users"}
```

Response:
```json
{
  "sql": "SELECT * FROM users LIMIT 100;",
  "data": [...],
  "success": true
}
```

## Configuration Files

### Backend

**File:** `backend/src/main/resources/application.properties`

Key properties:
```properties
server.port=8080
spring.datasource.url=jdbc:postgresql://localhost:5432/sql_ai_db
spring.datasource.username=postgres
spring.datasource.password=postgres
ollama.baseUrl=http://localhost:11434
ollama.model=llama3
query.timeout.seconds=5
logging.level.com.example=DEBUG
```

### Frontend

**File:** `frontend/.env.local`

```env
NEXT_PUBLIC_API_URL=http://localhost:8080/api
```

## Database Schema

### Users Table
```sql
CREATE TABLE users (
  id SERIAL PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) UNIQUE NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Orders Table
```sql
CREATE TABLE orders (
  id SERIAL PRIMARY KEY,
  user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  amount DECIMAL(10, 2) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Code Locations

### How to add a new feature

1. **Add SQL validation rule:**
   - File: `backend/src/main/java/com/example/validator/SqlValidator.java`
   - Method: `validate()`

2. **Modify AI prompt:**
   - File: `backend/src/main/java/com/example/service/OllamaService.java`
   - Method: `buildPrompt()`

3. **Add new UI component:**
   - File: `frontend/src/components/NewComponent.tsx`
   - Import in `ChatContainer.tsx`

4. **Add API endpoint:**
   - File: `backend/src/main/java/com/example/controller/AskController.java`
   - Create new `@PostMapping` or `@GetMapping`

5. **Update database schema:**
   - File: `backend/sql/init-db.sql`
   - Add `CREATE TABLE` statement

## Common Development Tasks

### Debug Backend

```bash
# Add breakpoint in IDE (IntelliJ/VSCode)
# Run with debugging:
mvn spring-boot:run -Dspring-boot.run.arguments="--debug"
```

### Debug Frontend

```bash
# Open browser DevTools (F12)
# Check console for errors
# Use React DevTools extension

# Or use VS Code debugger:
# Click "Run and Debug" in VS Code
```

### Enable SQL Logging

In `application.properties`:
```properties
spring.jpa.show-sql=true
logging.level.org.hibernate.SQL=DEBUG
```

### Enable Request/Response Logging

In `backend/src/main/java/com/example/controller/AskController.java`:
```java
log.info("Request: {}", request);
log.info("Response: {}", response);
```

## Testing

### Backend Unit Tests

```bash
# Run tests
mvn test

# Run specific test
mvn test -Dtest=SqlValidatorTest

# With coverage
mvn jacoco:report
```

### Frontend Unit Tests (Optional)

```bash
# Install testing library
npm install --save-dev @testing-library/react @testing-library/jest-dom

# Run tests
npm test
```

### API Integration Tests

```bash
# Use test scripts
./test-api.sh          # Linux/Mac
test-api.bat           # Windows

# Or use curl
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Show all users"}'
```

## Performance Tips

1. **Database:** Add indexes on frequently queried columns
   ```sql
   CREATE INDEX idx_created_at ON users(created_at);
   ```

2. **Backend:** Increase connection pool
   ```properties
   spring.datasource.hikari.maximum-pool-size=20
   ```

3. **Frontend:** Lazy load components
   ```typescript
   const Component = dynamic(() => import('./Component'))
   ```

4. **Ollama:** Increase model context window
   ```bash
   ollama run llama3 --num-ctx 4096
   ```

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Port already in use | Kill process: `lsof -ti:8080 \| xargs kill` |
| Database not found | Run: `psql -U postgres -f backend/sql/init-db.sql` |
| Ollama not responding | Restart: `docker restart ollama_service` |
| Frontend can't reach backend | Check: `NEXT_PUBLIC_API_URL` in `.env.local` |
| Timeout errors | Increase: `query.timeout.seconds` in properties |
| Memory issues | Increase Docker limits or reduce model size |

## File Cheat Sheet

| What | Where |
|------|-------|
| REST endpoints | `backend/controller/` |
| Business logic | `backend/service/` |
| Database access | `backend/service/DatabaseService.java` |
| SQL validation | `backend/validator/SqlValidator.java` |
| AI calls | `backend/service/OllamaService.java` |
| Config | `backend/src/main/resources/application.properties` |
| Main UI | `frontend/src/components/ChatContainer.tsx` |
| Styling | `frontend/src/app/globals.css` |
| API client | `frontend/src/lib/api.ts` |
| Components | `frontend/src/components/` |

## Git Workflow

```bash
# Clone
git clone <repo>
cd sql-ai-generator

# Create feature branch
git checkout -b feature/my-feature

# Make changes
# Test locally
mvn test  # backend
npm test  # frontend

# Commit
git add .
git commit -m "feat: add new feature"

# Push
git push origin feature/my-feature

# Create Pull Request on GitHub
```

## Documentation Files

- **[README.md](./README.md)** - Project overview
- **[SETUP.md](./SETUP.md)** - Setup instructions
- **[API-TESTING.md](./API-TESTING.md)** - API testing guide
- **[backend/README.md](./backend/README.md)** - Backend details
- **[frontend/README.md](./frontend/README.md)** - Frontend details

## Resources

- **Spring Boot:** https://spring.io/projects/spring-boot
- **Next.js:** https://nextjs.org/docs
- **PostgreSQL:** https://www.postgresql.org/docs/
- **Ollama:** https://ollama.ai
- **Docker:** https://docs.docker.com/
- **TypeScript:** https://www.typescriptlang.org/docs/

## Support

- Check logs first: `docker logs <container>`
- Verify services: `docker ps`
- Test API: `curl http://localhost:8080/api/ask/health`
- Check database: `psql -U postgres -d sql_ai_db -c "SELECT 1;"`

---

**Happy coding! 🚀**
