@echo off
REM Test the SQL AI Generator API with various queries

setlocal enabledelayedexpansion

set API_URL=http://localhost:8080/api

echo Testing SQL AI Generator API
echo ============================
echo.

REM Health check
echo 1. Health Check:
curl -s %API_URL%/ask/health
echo.
echo.

REM Test queries
set queries[1]=Show all users
set queries[2]=Get users created today
set queries[3]=Show all orders
set queries[4]=Users who placed orders
set queries[5]=Get top 5 users by amount

for /l %%i in (1,1,5) do (
    set /a num=%%i+1
    set query=!queries[%%i]!
    
    echo !num!. Query: "!query!"
    echo ---
    
    curl -s -X POST %API_URL%/ask ^
      -H "Content-Type: application/json" ^
      -d {"question": "!query!"}
    
    echo.
    echo.
    
    timeout /t 2 /nobreak
)

echo Testing complete!
