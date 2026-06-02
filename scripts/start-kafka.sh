#!/bin/bash
echo "🚀 Starting Kafka..."
docker compose up -d
echo "⏳ Waiting for Kafka to be ready..."
sleep 30
echo "✅ Kafka is ready!"
docker compose ps
