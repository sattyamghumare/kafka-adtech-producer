#!/bin/bash
BOOTSTRAP="localhost:9092"
CONTAINER="kafka"

echo "🎧 Listening to ALL AdTech events (Ctrl+C to stop)..."
echo ""

docker exec $CONTAINER kafka-console-consumer \
  --bootstrap-server $BOOTSTRAP \
  --whitelist "ad-impressions|ad-clicks|ad-conversions"
