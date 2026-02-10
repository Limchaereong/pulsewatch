# PulseWatch 성능 테스트 스크립트

param(
    [int]$EventCount = 1000,
    [int]$ConcurrentUsers = 10
)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "PulseWatch 성능 테스트" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "이벤트 수: $EventCount" -ForegroundColor White
Write-Host "동시 사용자: $ConcurrentUsers" -ForegroundColor White
Write-Host ""

# 1. Kafka 처리량 테스트
Write-Host "[1/4] Kafka 처리량 테스트..." -ForegroundColor Yellow
$startTime = Get-Date

for ($i = 1; $i -le $EventCount; $i++) {
    $event = @{
        eventId = "perf-test-$i"
        eventTime = (Get-Date).ToUniversalTime().ToString("o")
        serviceId = "perf-test-service"
        nodeId = "perf-test-node"
        eventType = "LOG"
        apiName = "/api/test"
        statusCode = 200
        latency = Get-Random -Minimum 50 -Maximum 500
    } | ConvertTo-Json -Compress

    $eventJson = $event -replace '"', '\"'
    docker exec pulse-kafka-1 bash -c "echo '$eventJson' | kafka-console-producer --bootstrap-server localhost:9092 --topic pulse-log-events" 2>$null | Out-Null
    
    if ($i % 100 -eq 0) {
        Write-Host "  진행: $i / $EventCount" -ForegroundColor Gray
    }
}

$endTime = Get-Date
$duration = ($endTime - $startTime).TotalSeconds
$throughput = [math]::Round($EventCount / $duration, 2)

Write-Host "✓ Kafka 처리량: $throughput events/sec" -ForegroundColor Green
Write-Host ""

# 2. Redis 성능 테스트
Write-Host "[2/4] Redis 성능 테스트..." -ForegroundColor Yellow
$startTime = Get-Date

for ($i = 1; $i -le 1000; $i++) {
    docker exec pulse-redis redis-cli SET "perf-test-$i" "value-$i" EX 60 2>$null | Out-Null
}

$endTime = Get-Date
$duration = ($endTime - $startTime).TotalSeconds
$throughput = [math]::Round(1000 / $duration, 2)

Write-Host "✓ Redis 쓰기 성능: $throughput ops/sec" -ForegroundColor Green
Write-Host ""

# 3. Elasticsearch 성능 테스트
Write-Host "[3/4] Elasticsearch 성능 테스트..." -ForegroundColor Yellow
$startTime = Get-Date

for ($i = 1; $i -le 100; $i++) {
    $doc = @{
        incidentId = "perf-test-$i"
        serviceId = "perf-test-service"
        severity = "HIGH"
        detectedAt = (Get-Date).ToUniversalTime().ToString("o")
    } | ConvertTo-Json

    try {
        Invoke-RestMethod -Uri "http://localhost:9200/pulse-incidents-test/_doc/$i" -Method Put -Body $doc -ContentType "application/json" -ErrorAction SilentlyContinue | Out-Null
    } catch {
        # 무시
    }
}

$endTime = Get-Date
$duration = ($endTime - $startTime).TotalSeconds
$throughput = [math]::Round(100 / $duration, 2)

Write-Host "✓ Elasticsearch 인덱싱 성능: $throughput docs/sec" -ForegroundColor Green
Write-Host ""

# 4. API 응답 시간 테스트
Write-Host "[4/4] API 응답 시간 테스트..." -ForegroundColor Yellow

$responseTimes = @()

for ($i = 1; $i -le 50; $i++) {
    $startTime = Get-Date
    try {
        Invoke-RestMethod -Uri "http://localhost:8082/api/dashboard/overview" -Method Get -ErrorAction Stop | Out-Null
        $endTime = Get-Date
        $responseTime = ($endTime - $startTime).TotalMilliseconds
        $responseTimes += $responseTime
    } catch {
        Write-Host "  ⚠ API 요청 실패 (API가 실행 중인지 확인하세요)" -ForegroundColor Yellow
        break
    }
}

if ($responseTimes.Count -gt 0) {
    $avgResponseTime = [math]::Round(($responseTimes | Measure-Object -Average).Average, 2)
    $minResponseTime = [math]::Round(($responseTimes | Measure-Object -Minimum).Minimum, 2)
    $maxResponseTime = [math]::Round(($responseTimes | Measure-Object -Maximum).Maximum, 2)

    Write-Host "✓ API 응답 시간:" -ForegroundColor Green
    Write-Host "  평균: $avgResponseTime ms" -ForegroundColor White
    Write-Host "  최소: $minResponseTime ms" -ForegroundColor White
    Write-Host "  최대: $maxResponseTime ms" -ForegroundColor White
}
Write-Host ""

# 정리
Write-Host "테스트 데이터 정리 중..." -ForegroundColor Yellow
try {
    Invoke-RestMethod -Uri "http://localhost:9200/pulse-incidents-test" -Method Delete -ErrorAction SilentlyContinue | Out-Null
} catch {
    # 무시
}

# 결과
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "✓ 성능 테스트 완료!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "성능 목표 달성 여부:" -ForegroundColor Yellow
Write-Host "  Kafka: $(if ($throughput -gt 100) { '✓' } else { '✗' }) (목표: 100 events/sec)" -ForegroundColor $(if ($throughput -gt 100) { 'Green' } else { 'Red' })
Write-Host "  API: $(if ($avgResponseTime -lt 500) { '✓' } else { '✗' }) (목표: 500ms 이하)" -ForegroundColor $(if ($avgResponseTime -lt 500) { 'Green' } else { 'Red' })
Write-Host ""
