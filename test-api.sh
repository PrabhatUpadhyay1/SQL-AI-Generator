#!/bin/bash

# Test the SQL AI Generator API with various queries

API_URL="http://localhost:8080/api"
QUERIES=(
  "Show all users"
  "Get users created today"
  "Show all orders"
  "Users who placed orders"
  "Get top 5 users by amount"
)

echo "Testing SQL AI Generator API"
echo "============================"
echo ""

# Health check
echo "1. Health Check:"
curl -s "$API_URL/ask/health"
echo ""
echo ""

# Test queries
for i in "${!QUERIES[@]}"; do
    query="${QUERIES[$i]}"
    num=$((i + 2))
    
    echo "$num. Query: \"$query\""
    echo "---"
    
    curl -s -X POST "$API_URL/ask" \
      -H "Content-Type: application/json" \
      -d "{\"question\": \"$query\"}" | python3 -m json.tool
    
    echo ""
    echo ""
    
    # Add delay between requests
    sleep 2
done

echo "Testing complete!"
