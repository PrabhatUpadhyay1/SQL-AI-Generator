# SQL AI Generator - Backend

Spring Boot REST API for AI-powered SQL query generation using Ollama.

## Architecture

- **Controller**: REST endpoints for query processing
- **Service**: Business logic orchestration (AskService, OllamaService, DatabaseService)
- **Validator**: SQL safety validation
- **Config**: Application configuration and WebClient setup
- **DTO**: Data transfer objects for API requests/responses

## Prerequisites

- Java 17+
- Maven 3.8+
- Docker & Docker Compose (for PostgreSQL and Ollama)

## Setup & Run

### 1. Start Infrastructure

```bash
docker-compose up -d
```

This starts:
- PostgreSQL on port 5432
- Ollama on port 11434

### 2. Pull Ollama Model

```bash
docker exec ollama_service ollama pull llama3
# or
docker exec ollama_service ollama pull deepseek-coder
```

Wait for the model to download (can take 10+ minutes).

### 3. Build & Run Backend

```bash
mvn clean install
mvn spring-boot:run
```

Backend starts on http://localhost:8080

### 4. Verify Health

```bash
curl http://localhost:8080/api/ask/health
```

Expected output: `System is healthy`

## API Endpoints

### POST /api/ask
Generate SQL query and execute it

**Request:**
```json
{
  "question": "Show all users created in the last 7 days"
}
```

**Response (Success):**
```json
{
  "sql": "SELECT * FROM users WHERE DATE(created_at) >= CURRENT_DATE - INTERVAL '7 days' LIMIT 100;",
  "data": [
    {"id": 1, "name": "Alice", "email": "alice@example.com", "created_at": "2024-01-01T00:00:00"},
    ...
  ],
  "success": true
}
```

**Response (Error):**
```json
{
  "error": "Error message",
  "success": false
}
```

### GET /api/ask/health
Health check endpoint

**Response:**
```
System is healthy
```

## Configuration

Edit `src/main/resources/application.properties`:

- `spring.datasource.url`: PostgreSQL connection string
- `spring.datasource.username`: Database user
- `spring.datasource.password`: Database password
- `ollama.baseUrl`: Ollama API endpoint
- `ollama.model`: Model name (llama3, deepseek-coder)
- `query.timeout.seconds`: Query execution timeout
- `query.max-limit`: Maximum rows returned

## Database Schema

### Users Table
```sql
id (SERIAL PRIMARY KEY)
name (VARCHAR)
email (VARCHAR UNIQUE)
created_at (TIMESTAMP DEFAULT NOW())
```

### Orders Table
```sql
id (SERIAL PRIMARY KEY)
user_id (INTEGER, FOREIGN KEY to users)
amount (DECIMAL)
created_at (TIMESTAMP DEFAULT NOW())
```

## Security Features

- ✅ SELECT-only queries enforcement
- ✅ Unsafe keyword blocking (DELETE, UPDATE, INSERT, DROP, ALTER, TRUNCATE)
- ✅ LIMIT 100 enforcement
- ✅ Query timeout (5 seconds default)
- ✅ SQL validation before execution
- ✅ Read-only database connection
- ✅ CORS configuration for frontend

## Troubleshooting

### PostgreSQL Connection Error
```
Check if PostgreSQL container is running:
docker ps | grep postgres
Check logs:
docker logs sql_ai_db
```

### Ollama Connection Error
```
Check if Ollama is running:
curl http://localhost:11434/api/tags
Pull model if needed:
docker exec ollama_service ollama pull llama3
```

### Query Timeout
Increase in application.properties:
```
query.timeout.seconds=10
```

### Memory Issues
If Ollama/PostgreSQL containers crash, increase Docker memory allocation and restart:
```
docker-compose down
docker-compose up -d
```

## Project Structure

```
backend/
├── pom.xml
├── docker-compose.yml
├── sql/
│   └── init-db.sql
├── src/main/
│   ├── java/com/example/
│   │   ├── SqlAiGeneratorApplication.java
│   │   ├── controller/
│   │   │   └── AskController.java
│   │   ├── service/
│   │   │   ├── AskService.java
│   │   │   ├── OllamaService.java
│   │   │   └── DatabaseService.java
│   │   ├── validator/
│   │   │   ├── SqlValidator.java
│   │   │   └── SqlValidationResult.java
│   │   ├── config/
│   │   │   ├── CorsConfig.java
│   │   │   ├── OllamaProperties.java
│   │   │   ├── QueryProperties.java
│   │   │   └── WebClientConfig.java
│   │   └── dto/
│   │       ├── AskRequest.java
│   │       ├── AskResponse.java
│   │       └── ollama/
│   │           ├── OllamaRequest.java
│   │           └── OllamaResponse.java
│   └── resources/
│       └── application.properties
└── .gitignore
```

## Testing Sample Queries

```bash
# Via curl
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Get all users"}'

# Via curl with complex query
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Show users who placed orders totaling more than 500"}'
```

## Next Steps

- Connect with Next.js frontend (http://localhost:3000)
- Monitor logs: `tail -f logs/application.log`
- Extend schema as needed
