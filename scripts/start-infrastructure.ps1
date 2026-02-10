# PulseWatch 인프라 시작 스크립트 (Windows)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Starting PulseWatch Infrastructure" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Docker가 실행 중인지 확인
Write-Host "Checking Docker..." -ForegroundColor Yellow
$dockerRunning = docker info 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "✗ Docker is not running. Please start Docker Desktop first." -ForegroundColor Red
    exit 1
}
Write-Host "✓ Docker is running" -ForegroundColor Green
Write-Host ""

# Docker Compose 시작
Write-Host "Starting Docker Compose..." -ForegroundColor Yellow
Set-Location docker
docker-compose up -d
Set-Location ..

if ($LASTEXITCODE -ne 0) {
    Write-Host "✗ Failed to start Docker Compose" -ForegroundColor Red
    exit 1
}

Write-Host "✓ Docker Compose started" -ForegroundColor Green
Write-Host ""

# 서비스가 준비될 때까지 대기
Write-Host "Waiting for services to be ready..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

# Health Check
Write-Host "`nPerforming Health Checks..." -ForegroundColor Yellow
Write-Host ""

# Zookeeper Health Check
Write-Host "Checking Zookeeper..." -ForegroundColor Cyan
$zkHealth = docker exec pulse-zookeeper nc -z localhost 2181 2>&1
if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ Zookeeper is healthy" -ForegroundColor Green
} else {
    Write-Host "✗ Zookeeper is not healthy" -ForegroundColor Red
}

# Kafka Health Check
Write-Host "`nChecking Kafka..." -ForegroundColor Cyan
docker exec pulse-kafka-1 kafka-broker-api-versions --bootstrap-server localhost:9092 2>&1 | Out-Null
if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ Kafka is healthy" -ForegroundColor Green
} else {
    Write-Host "✗ Kafka is not healthy" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Infrastructure Started Successfully!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Access Points:" -ForegroundColor Yellow
Write-Host "  - Kafka UI: http://localhost:8080" -ForegroundColor White
Write-Host ""
Write-Host "Next Steps:" -ForegroundColor Yellow
Write-Host "  1. Create Kafka topics: .\scripts\create-topics.ps1" -ForegroundColor White
Write-Host ""
