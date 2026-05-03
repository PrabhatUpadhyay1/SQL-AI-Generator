# API Testing Guide

## Prerequisites
- Backend running on http://localhost:8080
- PostgreSQL initialized with sample data
- Ollama with llama3 model pulled

## Health Check

```bash
curl http://localhost:8080/api/ask/health
```

Expected response: `System is healthy`

## Test Queries

### 1. Show All Users

**Command:**
```bash
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Show all users"}'
```

**Expected SQL:**
```sql
SELECT * FROM users LIMIT 100;
```

### 2. Users Created Today

**Command:**
```bash
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Get users created today"}'
```

**Expected SQL:**
```sql
SELECT * FROM users WHERE DATE(created_at) = CURRENT_DATE LIMIT 100;
```

### 3. Show All Orders

**Command:**
```bash
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Show all orders"}'
```

**Expected SQL:**
```sql
SELECT * FROM orders LIMIT 100;
```

### 4. Users with Orders

**Command:**
```bash
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Get users who placed orders"}'
```

**Expected SQL:**
```sql
SELECT DISTINCT u.* FROM users u 
JOIN orders o ON u.id = o.user_id 
LIMIT 100;
```

### 5. Users by Total Amount

**Command:**
```bash
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Show users ordered by total order amount descending"}'
```

**Expected SQL:**
```sql
SELECT u.*, SUM(o.amount) as total_amount 
FROM users u 
LEFT JOIN orders o ON u.id = o.user_id 
GROUP BY u.id 
ORDER BY total_amount DESC 
LIMIT 100;
```

### 6. Recent Orders

**Command:**
```bash
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Show orders from the last 7 days"}'
```

**Expected SQL:**
```sql
SELECT * FROM orders 
WHERE created_at >= NOW() - INTERVAL '7 days' 
LIMIT 100;
```

### 7. High-Value Orders

**Command:**
```bash
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Show orders with amount greater than 200"}'
```

**Expected SQL:**
```sql
SELECT * FROM orders 
WHERE amount > 200 
LIMIT 100;
```

### 8. User Order Counts

**Command:**
```bash
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Show each user and their number of orders"}'
```

**Expected SQL:**
```sql
SELECT u.name, COUNT(o.id) as order_count 
FROM users u 
LEFT JOIN orders o ON u.id = o.user_id 
GROUP BY u.id, u.name 
LIMIT 100;
```

## Python Test Script

```python
import requests
import json
import time

API_URL = "http://localhost:8080/api"

def test_health():
    """Test health endpoint"""
    try:
        response = requests.get(f"{API_URL}/ask/health")
        print(f"✓ Health: {response.text}")
        return True
    except Exception as e:
        print(f"✗ Health failed: {e}")
        return False

def test_query(question):
    """Test ask endpoint"""
    try:
        response = requests.post(
            f"{API_URL}/ask",
            json={"question": question},
            headers={"Content-Type": "application/json"}
        )
        data = response.json()
        
        if data.get("success"):
            print(f"\n✓ Query: {question}")
            print(f"  SQL: {data.get('sql')}")
            print(f"  Rows: {len(data.get('data', []))}")
            if data.get('data'):
                print(f"  First row: {data['data'][0]}")
        else:
            print(f"\n✗ Query: {question}")
            print(f"  Error: {data.get('error')}")
            
    except Exception as e:
        print(f"\n✗ Query: {question}")
        print(f"  Error: {e}")

# Run tests
if __name__ == "__main__":
    test_health()
    time.sleep(1)
    
    queries = [
        "Show all users",
        "Get users created today",
        "Show all orders",
        "Users who placed orders",
        "Orders with amount greater than 150",
    ]
    
    for query in queries:
        test_query(query)
        time.sleep(2)  # Delay between requests
```

## Validating Response

### Success Response Format

```json
{
  "sql": "SELECT * FROM users LIMIT 100;",
  "data": [
    {
      "id": 1,
      "name": "Alice Johnson",
      "email": "alice@example.com",
      "created_at": "2024-01-01T00:00:00"
    }
  ],
  "success": true
}
```

### Error Response Format

```json
{
  "error": "Invalid SQL generated: Unsafe keywords detected",
  "success": false
}
```

## Common Issues & Solutions

### Issue: Connection Refused
**Cause:** Backend not running
**Solution:** 
```bash
cd backend
mvn spring-boot:run
```

### Issue: Timeout Error
**Cause:** Ollama taking too long or not responsive
**Solution:**
```bash
# Check Ollama
curl http://localhost:11434/api/tags

# Increase timeout in application.properties
query.timeout.seconds=10
```

### Issue: Database Error
**Cause:** PostgreSQL not initialized or query failing
**Solution:**
```bash
# Check connection
psql -U postgres -d sql_ai_db -c "SELECT COUNT(*) FROM users;"

# Re-initialize if needed
psql -U postgres -f backend/sql/init-db.sql
```

### Issue: Invalid SQL Generated
**Cause:** AI model generating incorrect SQL
**Solution:**
- Check if model is correct: `ollama list`
- Rephrase your question
- Wait for model to fully load

## Performance Testing

### Load Testing with Apache Bench

```bash
# Make 100 requests with 10 concurrent connections
ab -n 100 -c 10 -p request.json -T application/json \
  http://localhost:8080/api/ask
```

Where `request.json`:
```json
{"question": "Show all users"}
```

### Load Testing with wrk

```bash
# Installation
brew install wrk  # macOS
# or apt-get install wrk  # Linux

# Run load test
wrk -t12 -c400 -d30s --script=api_test.lua \
  http://localhost:8080/api/ask
```

Where `api_test.lua`:
```lua
request = function()
    wrk.method = "POST"
    wrk.headers["Content-Type"] = "application/json"
    wrk.body = '{"question": "Show all users"}'
    return wrk.format(nil)
end
```

## Monitoring & Debugging

### View Backend Logs

```bash
# Docker
docker logs -f sql_ai_backend

# Local
tail -f logs/application.log
```

### Enable Debug Logging

In `application.properties`:
```properties
logging.level.com.example=DEBUG
logging.level.org.springframework=DEBUG
```

### Database Query Verification

```bash
# Connect to PostgreSQL
psql -U postgres -d sql_ai_db

# Check tables
\dt

# Count rows
SELECT COUNT(*) FROM users;
SELECT COUNT(*) FROM orders;

# View sample data
SELECT * FROM users LIMIT 5;
SELECT * FROM orders LIMIT 5;
```

## Expected Results Summary

| Query | Expected Rows | Status |
|-------|----------------|--------|
| Show all users | 10 | ✓ |
| Show all orders | 10 | ✓ |
| Users created today | 2-10 | ✓ |
| Orders > 200 | 3-5 | ✓ |
| Users with orders | 7 | ✓ |

---

**Note:** Results may vary based on the timestamp when tests are run.
