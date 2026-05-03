#!/bin/bash

# SQL AI Generator - Quick Start Script
# This script automates the setup of the entire system

set -e

echo "================================================"
echo "SQL AI Generator - Automated Setup"
echo "================================================"
echo ""

# Color codes
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    echo -e "${YELLOW}Docker is not installed. Please install Docker first.${NC}"
    echo "Visit: https://docs.docker.com/get-docker/"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo -e "${YELLOW}Docker Compose is not installed. Please install Docker Compose first.${NC}"
    echo "Visit: https://docs.docker.com/compose/install/"
    exit 1
fi

echo -e "${BLUE}Step 1: Checking Docker installation...${NC}"
docker --version
docker-compose --version
echo -e "${GREEN}✓ Docker is ready${NC}"
echo ""

echo -e "${BLUE}Step 2: Starting services with Docker Compose...${NC}"
docker-compose -f docker-compose.full.yml up -d
echo -e "${GREEN}✓ Services started${NC}"
echo ""

echo -e "${BLUE}Step 3: Waiting for PostgreSQL to be ready...${NC}"
sleep 10
docker-compose -f docker-compose.full.yml exec -T postgres pg_isready -U postgres
echo -e "${GREEN}✓ PostgreSQL is ready${NC}"
echo ""

echo -e "${BLUE}Step 4: Waiting for Ollama to be ready...${NC}"
sleep 5
until curl -s http://localhost:11434/api/tags > /dev/null; do
  echo "Waiting for Ollama..."
  sleep 5
done
echo -e "${GREEN}✓ Ollama is ready${NC}"
echo ""

echo -e "${BLUE}Step 5: Pulling AI model (llama3)...${NC}"
echo "This may take 5-10 minutes depending on your internet speed..."
docker exec ollama_service ollama pull llama3
echo -e "${GREEN}✓ Model downloaded${NC}"
echo ""

echo -e "${BLUE}Step 6: Waiting for Backend to be ready...${NC}"
until curl -s http://localhost:8080/api/ask/health > /dev/null; do
  echo "Waiting for Backend..."
  sleep 5
done
echo -e "${GREEN}✓ Backend is ready${NC}"
echo ""

echo "================================================"
echo -e "${GREEN}Setup Complete!${NC}"
echo "================================================"
echo ""
echo "System is now running. Access it at:"
echo ""
echo -e "${BLUE}Frontend (UI):${NC}   http://localhost:3000"
echo -e "${BLUE}Backend (API):${NC}   http://localhost:8080/api"
echo -e "${BLUE}Ollama (LLM):${NC}    http://localhost:11434"
echo -e "${BLUE}Database:${NC}        localhost:5432"
echo ""
echo "Try asking:"
echo '  - "Show all users"'
echo '  - "Get users created today"'
echo '  - "Show orders with total amount"'
echo ""
echo "To stop all services:"
echo "  docker-compose -f docker-compose.full.yml down"
echo ""
echo "To view logs:"
echo "  docker-compose -f docker-compose.full.yml logs -f"
echo ""
