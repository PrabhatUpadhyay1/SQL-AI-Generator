# Deployment Checklist

Use this checklist before deploying to production.

## Pre-Deployment

- [ ] All code committed to Git
- [ ] All tests passing: `mvn test && npm test`
- [ ] No console errors or warnings
- [ ] No hardcoded credentials or secrets
- [ ] All environment variables documented
- [ ] Database backups created
- [ ] Load testing completed
- [ ] Security audit completed

## Database

- [ ] PostgreSQL 14+ installed
- [ ] Database `sql_ai_db` created
- [ ] Tables created: `users`, `orders`
- [ ] Indexes created for performance
- [ ] Seed data loaded or migration plan ready
- [ ] Backup strategy implemented
- [ ] Connection pooling configured
- [ ] SSL connections enabled (if required)

```bash
# Verify database
psql -U postgres -d sql_ai_db -c "SELECT * FROM users LIMIT 1;"
```

## Backend (Spring Boot)

- [ ] Java 17+ installed
- [ ] Maven 3.8+ installed
- [ ] Application builds successfully: `mvn clean build`
- [ ] No errors on startup: `mvn spring-boot:run`
- [ ] Health endpoint responds: `GET /api/ask/health`
- [ ] API endpoints tested: `POST /api/ask`
- [ ] Logs are being written
- [ ] Configuration externalized (not hardcoded)
- [ ] CORS configured for frontend domain
- [ ] Error handling in place
- [ ] Query timeout set appropriately
- [ ] Connection pool sized correctly

Configuration checks:
```bash
# Verify Spring Boot starts without errors
mvn spring-boot:run

# Check logs
tail -f logs/application.log

# Test health endpoint
curl http://localhost:8080/api/ask/health
```

## Frontend (Next.js)

- [ ] Node.js 18+ installed
- [ ] npm dependencies installed: `npm install`
- [ ] Build successful: `npm run build`
- [ ] No TypeScript errors: `npm run type-check`
- [ ] ESLint passes: `npm run lint`
- [ ] Environment variables set correctly: `NEXT_PUBLIC_API_URL`
- [ ] API client configured for backend URL
- [ ] Error boundaries in place
- [ ] Loading states working
- [ ] Responsive design verified

Frontend checks:
```bash
# Type checking
npm run type-check

# Build
npm run build

# Test start
npm start

# Verify can reach backend
curl http://localhost:8080/api/ask/health
```

## Ollama AI

- [ ] Ollama installed and running
- [ ] Model pulled: `ollama pull llama3`
- [ ] Model loaded and responding
- [ ] API endpoint accessible: `curl http://localhost:11434/api/tags`
- [ ] Sufficient memory allocated (4GB minimum recommended)
- [ ] Model size appropriate for deployment environment

```bash
# Verify Ollama
ollama list
curl http://localhost:11434/api/tags
```

## Docker (if using)

- [ ] Docker daemon running
- [ ] Docker Compose installed
- [ ] All images build successfully:
  ```bash
  docker build -t sql-ai-backend:1.0 backend/
  docker build -t sql-ai-frontend:1.0 frontend/
  ```
- [ ] docker-compose.yml volumes configured
- [ ] Environment variables passed correctly
- [ ] Health checks configured
- [ ] Resource limits set appropriately
- [ ] Networks configured for inter-service communication

```bash
# Build images
docker build -t sql-ai-backend:1.0 backend/
docker build -t sql-ai-frontend:1.0 frontend/

# Test compose
docker-compose -f docker-compose.full.yml config

# Start stack
docker-compose -f docker-compose.full.yml up -d

# Verify all running
docker-compose -f docker-compose.full.yml ps
```

## API Testing

- [ ] Health endpoint responds: `GET /api/ask/health`
- [ ] Sample queries tested:
  - [ ] `"Show all users"`
  - [ ] `"Get users created today"`
  - [ ] `"Show all orders"`
- [ ] Error handling tested:
  - [ ] Empty question
  - [ ] Invalid SQL attempted
  - [ ] Database connection failure
- [ ] Response format validated
- [ ] Data integrity verified
- [ ] Performance acceptable (< 3 seconds)

```bash
# Test API
curl http://localhost:8080/api/ask/health

curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Show all users"}'
```

## Security

- [ ] SQL injection prevention verified
- [ ] DELETE/UPDATE/INSERT blocked
- [ ] LIMIT 100 enforced
- [ ] Query timeout set
- [ ] No sensitive data in logs
- [ ] CORS whitelist configured
- [ ] SSL/TLS enabled (if production)
- [ ] Secrets not in version control
- [ ] Database credentials encrypted/managed
- [ ] API rate limiting considered

Security verification:
```bash
# Test SQL injection attempt
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Show users; DROP TABLE users;"}'

# Should fail with security error
```

## Performance

- [ ] Response time < 3 seconds for typical query
- [ ] Database query < 500ms
- [ ] No memory leaks detected
- [ ] Connection pool sizing verified
- [ ] Load testing completed
- [ ] Caching strategy in place (if applicable)
- [ ] Database indexes optimized
- [ ] Slow queries identified and optimized

Performance testing:
```bash
# Test response time
time curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Show all users"}'
```

## Monitoring & Logging

- [ ] Application logs configured
- [ ] Error logs monitored
- [ ] Access logs enabled
- [ ] Database query logging (if needed)
- [ ] Log rotation configured
- [ ] Log aggregation setup (if centralized)
- [ ] Alerts configured for errors
- [ ] Health check monitoring in place
- [ ] Metrics collection enabled
- [ ] Dashboards created

## Deployment Environment

### Production Server

- [ ] OS and patches up to date
- [ ] Firewall rules configured
- [ ] SSH key authentication enabled
- [ ] Fail2Ban or similar installed
- [ ] Regular backups scheduled
- [ ] Recovery procedures tested
- [ ] Monitoring tools installed
- [ ] Resource limits configured

### Network

- [ ] Reverse proxy (nginx) configured
- [ ] SSL/TLS certificates valid
- [ ] DNS records updated
- [ ] Load balancer configured (if applicable)
- [ ] Firewall rules for all services
- [ ] Port forwarding configured correctly

### Storage

- [ ] Database location on reliable storage
- [ ] Backup storage separate from primary
- [ ] Disk space monitored
- [ ] Backup retention policy in place
- [ ] Disaster recovery plan documented

## Post-Deployment

- [ ] Application accessible via frontend URL
- [ ] API endpoints responding correctly
- [ ] Database operations working
- [ ] Logs being written correctly
- [ ] Health checks passing
- [ ] Monitoring/alerts working
- [ ] Performance metrics normal
- [ ] User acceptance testing passed
- [ ] Documentation updated
- [ ] Team trained on deployment

## Rollback Plan

- [ ] Previous version tagged and backed up
- [ ] Rollback procedure documented
- [ ] Rollback tested (at least documented)
- [ ] Communication plan for incidents
- [ ] Incident response team notified

## Documentation

- [ ] Setup guide updated with production details
- [ ] API documentation current
- [ ] Architecture diagram updated
- [ ] Troubleshooting guide prepared
- [ ] Runbook for common issues created
- [ ] Change log updated
- [ ] Version numbers updated

## Sign-Off

- [ ] QA Lead: ___________________ Date: _______
- [ ] DevOps Lead: ___________________ Date: _______
- [ ] Product Owner: ___________________ Date: _______
- [ ] Tech Lead: ___________________ Date: _______

## Deployment Notes

```
Date: _______________
Deployed by: _______________
Version: _______________
Environment: _______________
Changes: _______________
Known Issues: _______________
Follow-up Actions: _______________
```

---

**Save this form with each deployment for audit trail and reference.**
