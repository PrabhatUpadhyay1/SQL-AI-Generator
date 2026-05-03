@echo off
REM SQL AI Generator - Quick Start Script for Windows
REM This script automates the setup of the entire system

setlocal enabledelayedexpansion

echo.
echo ================================================
echo SQL AI Generator - Automated Setup (Windows)
echo ================================================
echo.

REM Check if Docker is installed
docker --version >nul 2>&1
if errorlevel 1 (
    echo Docker is not installed. Please install Docker first.
    echo Visit: https://docs.docker.com/get-docker/
    exit /b 1
)

docker-compose --version >nul 2>&1
if errorlevel 1 (
    echo Docker Compose is not installed. Please install Docker Compose first.
    echo Visit: https://docs.docker.com/compose/install/
    exit /b 1
)

echo Step 1: Checking Docker installation...
docker --version
docker-compose --version
echo OK
echo.

echo Step 2: Starting services with Docker Compose...
docker-compose -f docker-compose.full.yml up -d
if errorlevel 1 (
    echo Error starting services
    exit /b 1
)
echo OK
echo.

echo Step 3: Waiting for services to be ready...
timeout /t 15
echo.

echo Step 4: Pulling AI model (llama3)...
echo This may take 5-10 minutes depending on your internet speed...
docker exec ollama_service ollama pull llama3
if errorlevel 1 (
    echo Error pulling model - continuing anyway
)
echo.

echo ================================================
echo Setup Complete!
echo ================================================
echo.
echo System is now running. Access it at:
echo.
echo Frontend (UI):   http://localhost:3000
echo Backend (API):   http://localhost:8080/api
echo Ollama (LLM):    http://localhost:11434
echo Database:        localhost:5432
echo.
echo Try asking:
echo   - "Show all users"
echo   - "Get users created today"
echo   - "Show orders with total amount"
echo.
echo To stop all services:
echo   docker-compose -f docker-compose.full.yml down
echo.
echo To view logs:
echo   docker-compose -f docker-compose.full.yml logs -f
echo.
pause
