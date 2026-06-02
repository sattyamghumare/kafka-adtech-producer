#!/bin/bash
BOOTSTRAP="localhost:9092"
CONTAINER="kafka"

echo "📦 Creating AdTech topics..."

docker exec $CONTAINER kafka-topics --bootstrap-server $BOOTSTRAP \
  --create --topic ad-impressions --partitions 12 --replication-factor 1 \
  --if-not-exists

docker exec $CONTAINER kafka-topics --bootstrap-server $BOOTSTRAP \
  --create --topic ad-clicks --partitions 6 --replication-factor 1 \
  --if-not-exists

docker exec $CONTAINER kafka-topics --bootstrap-server $BOOTSTRAP \
  --create --topic ad-conversions --partitions 6 --replication-factor 1 \
  --if-not-exists

echo "✅ Topics created!"
docker exec $CONTAINER kafka-topics --bootstrap-server $BOOTSTRAP --list
