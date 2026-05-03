# SQL AI Generator - Complete Setup Guide

Complete AI-powered system for converting natural language to SQL queries.

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      Next.js 14 Frontend                     │
│        (Chat UI, SQL Preview, Result Tables)                │
│              http://localhost:3000                           │
└──────────────────────┬──────────────────────────────────────┘
                       │ REST API
                       │ /api/ask
                       ▼
┌─────────────────────────────────────────────────────────────┐
│              Spring Boot 3.2 Backend                         │
│         (REST API, SQL Generation, Validation)              │
│              http://localhost:8080                           │
└──────────────────────┬──────────────────────────────────────┘
                       │              │
            Calls Ollama API      Query SQL
                       │              │
                       ▼              ▼
          ┌──────────────────────────────────────┐
          │       Ollama LLM Service              │
          │   (Local AI Model - llama3)           │
          │   http://localhost:11434              │
          └──────────────────────────────────────┘
                                    │
                                    │ JDBC
                                    ▼
          ┌──────────────────────────────────────┐
          │    PostgreSQL Database                │
          │   (Users & Orders Tables)             │
          │   localhost:5432                      │
          └──────────────────────────────────────┘
```

## Quick Start (Recommended)

### Option A: Using Docker Compose (Easiest)

**Prerequisites:**
- Docker & Docker Compose installed
- 8GB RAM minimum
- Internet connection (to download images)

**Steps:**

1. **Start all services:**

```bash
cd /path/to/sql-ai-generator
docker-compose -f docker-compose.full.yml up -d
```

Wait for all containers to be healthy (2-3 minutes):
```bash
docker-compose -f docker-compose.full.yml ps
```

2. **Pull Ollama model (first time only):**

```bash
docker exec ollama_service ollama pull llama3
# This takes 5-10 minutes, depending on internet speed
```

3. **Access the system:**

- Frontend: http://localhost:3000
- Backend: http://localhost:8080/api
- Ollama: http://localhost:11434

### Option B: Manual Setup (Local Development)

**Prerequisites:**
- Java 17+ (JDK)
- Maven 3.8+
- Node.js 18+
- PostgreSQL 14+
- Ollama installed

**Steps:**

#### 1. Start PostgreSQL

```bash
# macOS with Homebrew
brew services start postgresql

# Windows (if installed)
# Or use Docker:
docker run --name postgres -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d postgres:16-alpine
```

Initialize database:
```bash
psql -U postgres -f backend/sql/init-db.sql
```

#### 2. Start Ollama

```bash
# macOS/Linux
ollama serve

# Windows
# Download from https://ollama.ai and run the installer
```

In a new terminal, pull the model:
```bash
ollama pull llama3
# or: ollama pull deepseek-coder
```

#### 3. Start Backend (Spring Boot)

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend will be available at: http://localhost:8080

#### 4. Start Frontend (Next.js)

In a new terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend will be available at: http://localhost:3000

## Configuration

### Backend Configuration

Edit `backend/src/main/resources/application.properties`:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/sql_ai_db
spring.datasource.username=postgres
spring.datasource.password=postgres

# Ollama
ollama.baseUrl=http://localhost:11434
ollama.model=llama3  # or deepseek-coder

# Query Execution
query.timeout.seconds=5
query.max-limit=100

# Logging
logging.level.com.example=DEBUG
```

### Frontend Configuration

Create `frontend/.env.local`:

```env
NEXT_PUBLIC_API_URL=http://localhost:8080/api
```

For production/remote backend:
```env
NEXT_PUBLIC_API_URL=https://your-backend-domain.com/api
```

## Usage Examples

### Example 1: Basic Query

**User Query:**
```
"Show all users"
```

**Generated SQL:**
```sql
SELECT * FROM users LIMIT 100;
```

**Result:**
| id | name | email | created_at |
|----|------|-------|-----------|
| 1 | Alice | alice@example.com | 2024-01-01 |
| 2 | Bob | bob@example.com | 2024-01-02 |

### Example 2: Complex Query

**User Query:**
```
"Get users who placed orders totaling more than 500"
```

**Generated SQL:**
```sql
SELECT DISTINCT u.* FROM users u
JOIN orders o ON u.id = o.user_id
GROUP BY u.id
HAVING SUM(o.amount) > 500
LIMIT 100;
```

### Example 3: Date-based Query

**User Query:**
```
"Users created in the last 7 days"
```

**Generated SQL:**
```sql
SELECT * FROM users 
WHERE DATE(created_at) >= CURRENT_DATE - INTERVAL '7 days'
LIMIT 100;
```

## API Reference

### Health Check

```bash
curl http://localhost:8080/api/ask/health
```

### Ask Question

**Endpoint:** `POST /api/ask`

**Request:**
```bash
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Show all users created today"}'
```

**Response (Success):**
```json
{
  "sql": "SELECT * FROM users WHERE DATE(created_at)=CURRENT_DATE LIMIT 100;",
  "data": [
    {
      "id": 1,
      "name": "Alice Johnson",
      "email": "alice@example.com",
      "created_at": "2024-01-15T00:00:00"
    }
  ],
  "success": true
}
```

**Response (Error):**
```json
{
  "error": "Invalid SQL generated: Unsafe keywords detected",
  "success": false
}
```

## Database Schema

### users table

```sql
CREATE TABLE users (
  id SERIAL PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) UNIQUE NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### orders table

```sql
CREATE TABLE orders (
  id SERIAL PRIMARY KEY,
  user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  amount DECIMAL(10, 2) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Sample Data

- **10 users** (Alice, Bob, Charlie, Diana, Eve, Frank, Grace, Henry, Iris, Jack)
- **10 orders** distributed across users with various amounts

Query to verify:
```bash
psql -U postgres -d sql_ai_db -c "SELECT * FROM users LIMIT 5;"
psql -U postgres -d sql_ai_db -c "SELECT COUNT(*) FROM orders;"
```

## Troubleshooting

### Issue: "Connection refused" on port 5432

**Solution:**
```bash
# Check if PostgreSQL is running
docker ps | grep postgres

# Or start PostgreSQL
docker run --name postgres -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d postgres:16-alpine
```

### Issue: "Cannot connect to Ollama"

**Solution:**
```bash
# Check Ollama status
curl http://localhost:11434/api/tags

# Start Ollama (macOS/Linux)
ollama serve

# Pull model if not already done
ollama pull llama3
```

### Issue: "Model not found" error

**Solution:**
```bash
# List available models
ollama list

# Pull required model
ollama pull llama3
# or
ollama pull deepseek-coder

# Update application.properties with correct model name
# ollama.model=llama3
```

### Issue: Query timeout

**Solution:**
Increase timeout in `application.properties`:
```properties
query.timeout.seconds=10  # Increase from 5 to 10
```

### Issue: Out of memory errors

**Solution:**
For Docker:
```bash
# Stop containers
docker-compose -f docker-compose.full.yml down

# Update resource limits in docker-compose.full.yml
services:
  postgres:
    # Add:
    mem_limit: 2gb
  ollama:
    # Add:
    mem_limit: 4gb
  backend:
    # Add:
    mem_limit: 2gb
  frontend:
    # Add:
    mem_limit: 1gb

# Restart
docker-compose -f docker-compose.full.yml up -d
```

### Issue: Frontend can't reach backend

**Solution:**
1. Check backend is running: `curl http://localhost:8080/api/ask/health`
2. Update `frontend/.env.local`: `NEXT_PUBLIC_API_URL=http://localhost:8080/api`
3. Clear Next.js cache: `rm -rf frontend/.next`
4. Restart frontend: `npm run dev`

## Monitoring & Logs

### Backend Logs

```bash
# Docker
docker logs -f sql_ai_backend

# Local Maven
mvn spring-boot:run | tail -f
```

### Frontend Logs

```bash
# Docker
docker logs -f sql_ai_frontend

# Local Node
npm run dev
```

### Database Logs

```bash
# Docker
docker logs -f sql_ai_db

# Local psql
psql -U postgres -d sql_ai_db
```

## Performance Tuning

### Database Optimization

```sql
-- Create indexes for faster queries
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_created_at ON orders(created_at);
```

### Backend Optimization

```properties
# Increase connection pool
spring.datasource.hikari.maximum-pool-size=20

# Cache Ollama responses (optional)
# Implement caching layer in OllamaService
```

### Frontend Optimization

```bash
# Build for production
npm run build

# Analyze bundle size
npm install -g next-bundle-analyzer
next-bundle-analyzer
```

## Security Considerations

✅ **Already Implemented:**
- SELECT-only query enforcement
- Unsafe keyword blocking (DELETE, UPDATE, INSERT, DROP, ALTER, TRUNCATE)
- LIMIT 100 enforcement
- Query timeout (5 seconds)
- SQL validation before execution
- Read-only database connection
- CORS configuration

**Additional Recommendations:**
- Use read-only database user for app
- Enable PostgreSQL SSL connections in production
- Set up reverse proxy (nginx) for backend
- Implement rate limiting on API endpoints
- Add authentication/authorization layer
- Use environment variables for secrets (not in config)
- Regular database backups

## Deployment Options

### Option 1: Docker Compose (Recommended for small deployments)

```bash
docker-compose -f docker-compose.full.yml up -d
```

### Option 2: Kubernetes

Requirements:
- Kubernetes cluster (minikube, EKS, AKS, GKE)
- kubectl installed

Create manifests:
- `k8s/postgres-deployment.yaml`
- `k8s/ollama-deployment.yaml`
- `k8s/backend-deployment.yaml`
- `k8s/frontend-deployment.yaml`
- `k8s/services.yaml`

Deploy:
```bash
kubectl apply -f k8s/
```

### Option 3: Cloud Platforms

**Vercel (Frontend):**
1. Push code to GitHub
2. Connect to Vercel
3. Set `NEXT_PUBLIC_API_URL` environment variable
4. Deploy

**Railway/Render/Heroku (Backend):**
1. Push to GitHub
2. Connect to platform
3. Configure PostgreSQL connection
4. Set Ollama endpoint (if external)
5. Deploy

## Extending the System

### Add New Table

1. Update database schema: `backend/sql/init-db.sql`
2. Update AI prompt in `OllamaService.java`
3. Add examples to prompt

### Add Query Features

1. Modify `SqlValidator.java` for new rules
2. Update `OllamaService.java` prompt with new examples
3. Test with frontend

### Add Authentication

1. Add Spring Security to backend
2. Implement JWT token generation
3. Add login page to frontend
4. Update API client to include token

### Add Query History

1. Create `query_history` table
2. Add endpoints to save/retrieve history
3. Add history panel to frontend UI

## Performance Benchmarks

Tested system specifications:
- **CPU:** 4 cores
- **RAM:** 8GB
- **Storage:** 20GB SSD

Expected performance:
- **API Response:** 1-3 seconds (includes Ollama inference)
- **Query Execution:** < 500ms
- **Page Load:** < 2 seconds
- **Concurrent Users:** 10-20

## Support & Resources

- **Backend Issues:** Check `backend/README.md`
- **Frontend Issues:** Check `frontend/README.md`
- **Database Issues:** PostgreSQL documentation
- **Ollama Issues:** https://ollama.ai
- **Spring Boot Docs:** https://spring.io/projects/spring-boot
- **Next.js Docs:** https://nextjs.org/docs

## License

MIT License - Feel free to use and modify for your projects

## Contributing

To contribute:
1. Fork the repository
2. Create feature branch
3. Commit changes
4. Push to branch
5. Create Pull Request
