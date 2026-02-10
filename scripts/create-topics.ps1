# Kafka Topics 생성 스크립트 (Windows)

Write-Host "Creating Kafka Topics..." -ForegroundColor Green

# Wait for Kafka to be ready
Start-Sleep -Seconds 10

# pulse-log-events Topic
Write-Host "`nCreating pulse-log-events topic..." -ForegroundColor Yellow
docker exec pulse-kafka-1 kafka-topics --create `
  --bootstrap-server localhost:9092 `
  --topic pulse-log-events `
  --partitions 12 `
  --replication-factor 3 `
  --config retention.ms=604800000 `
  --config compression.type=snappy `
  --if-not-exists

Write-Host "✓ pulse-log-events topic created" -ForegroundColor Green

# pulse-metric-events Topic
Write-Host "`nCreating pulse-metric-events topic..." -ForegroundColor Yellow
docker exec pulse-kafka-1 kafka-topics --create `
  --bootstrap-server localhost:9092 `
  --topic pulse-metric-events `
  --partitions 6 `
  --replication-factor 3 `
  --config retention.ms=604800000 `
  --config compression.type=snappy `
  --if-not-exists

Write-Host "✓ pulse-metric-events topic created" -ForegroundColor Green

# pulse-auth-events Topic
Write-Host "`nCreating pulse-auth-events topic..." -ForegroundColor Yellow
docker exec pulse-kafka-1 kafka-topics --create `
  --bootstrap-server localhost:9092 `
  --topic pulse-auth-events `
  --partitions 3 `
  --replication-factor 3 `
  --config retention.ms=604800000 `
  --config compression.type=snappy `
  --if-not-exists

Write-Host "✓ pulse-auth-events topic created" -ForegroundColor Green

# pulse-incidents Topic (새로 추가)
Write-Host "`nCreating pulse-incidents topic..." -ForegroundColor Yellow
docker exec pulse-kafka-1 kafka-topics --create `
  --bootstrap-server localhost:9092 `
  --topic pulse-incidents `
  --partitions 6 `
  --replication-factor 3 `
  --config retention.ms=2592000000 `
  --config compression.type=snappy `
  --if-not-exists

Write-Host "✓ pulse-incidents topic created" -ForegroundColor Green

# pulse-window-states Topic (새로 추가)
Write-Host "`nCreating pulse-window-states topic..." -ForegroundColor Yellow
docker exec pulse-kafka-1 kafka-topics --create `
  --bootstrap-server localhost:9092 `
  --topic pulse-window-states `
  --partitions 12 `
  --replication-factor 3 `
  --config retention.ms=86400000 `
  --config compression.type=snappy `
  --if-not-exists

Write-Host "✓ pulse-window-states topic created" -ForegroundColor Green

# List all topics
Write-Host "`nAll topics:" -ForegroundColor Cyan
docker exec pulse-kafka-1 kafka-topics --list --bootstrap-server localhost:9092

Write-Host "`n✓ All topics created successfully!" -ForegroundColor Green