#!/bin/bash

echo "Creating Kafka Topics..."

# Wait for Kafka to be ready
sleep 10

# pulse-log-events Topic
docker exec pulse-kafka-1 kafka-topics --create \
  --bootstrap-server localhost:9092 \
  --topic pulse-log-events \
  --partitions 12 \
  --replication-factor 3 \
  --config retention.ms=604800000 \
  --config compression.type=snappy \
  --if-not-exists

echo "✓ pulse-log-events topic created"

# pulse-metric-events Topic
docker exec pulse-kafka-1 kafka-topics --create \
  --bootstrap-server localhost:9092 \
  --topic pulse-metric-events \
  --partitions 6 \
  --replication-factor 3 \
  --config retention.ms=604800000 \
  --config compression.type=snappy \
  --if-not-exists

echo "✓ pulse-metric-events topic created"

# pulse-auth-events Topic
docker exec pulse-kafka-1 kafka-topics --create \
  --bootstrap-server localhost:9092 \
  --topic pulse-auth-events \
  --partitions 3 \
  --replication-factor 3 \
  --config retention.ms=604800000 \
  --config compression.type=snappy \
  --if-not-exists

echo "✓ pulse-auth-events topic created"

# List all topics
echo ""
echo "All topics:"
docker exec pulse-kafka-1 kafka-topics --list --bootstrap-server localhost:9092

echo ""
echo "✓ All topics created successfully!"
