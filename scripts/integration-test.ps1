# PulseWatch 통합 테스트 스크립트

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "PulseWatch 통합 테스트" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. 인프라 상태 확인
Write-Host "[1/6] 인프라 상태 확인..." -ForegroundColor Yellow
.\scripts\check-system-status.ps1
if ($LASTEXITCODE -ne 0) {
    Write-Host "✗ 인프라가 실행되지 않았습니다. start-infrastructure.ps1을 먼저 실행하세요." -ForegroundColor Red
    exit 1
}
Write-Host "✓ 인프라 정상" -ForegroundColor Green
Write-Host ""

# 2. Kafka Topic 확인
Write-Host "[2/6] Kafka Topic 확인..." -ForegroundColor Yellow
$topics = @("pulse-log-events", "pulse-metric-events", "pulse-auth-events", "pulse-incidents")
$allTopicsExist = $true

foreach ($topic in $topics) {
    $result = docker exec pulse-kafka-1 kafka-topics --list --bootstrap-server localhost:9092 2>$null | Select-String $topic
    if ($result) {
        Write-Host "  ✓ $topic 존재" -ForegroundColor Green
    } else {
        Write-Host "  ✗ $topic 없음" -ForegroundColor Red
        $allTopicsExist = $false
    }
}

if (-not $allTopicsExist) {
    Write-Host "✗ 일부 Topic이 없습니다. create-topics.ps1을 실행하세요." -ForegroundColor Red
    exit 1
}
Write-Host ""

# 3. 테스트 이벤트 전송
Write-Host "[3/6] 테스트 이벤트 전송..." -ForegroundColor Yellow
$testEvent = @{
    eventId = "test-$(Get-Date -Format 'yyyyMMddHHmmss')"
    eventTime = (Get-Date).ToUniversalTime().ToString("o")
    serviceId = "test-service"
    nodeId = "test-node"
    eventType = "LOG"
    apiName = "/api/test"
    statusCode = 500
    latency = 1500
    errorCode = "INTERNAL_ERROR"
} | ConvertTo-Json

$testEventJson = $testEvent -replace '"', '\"'

try {
    docker exec pulse-kafka-1 bash -c "echo '$testEventJson' | kafka-console-producer --bootstrap-server localhost:9092 --topic pulse-log-events" 2>$null
    Write-Host "✓ 테스트 이벤트 전송 성공" -ForegroundColor Green
} catch {
    Write-Host "✗ 테스트 이벤트 전송 실패" -ForegroundColor Red
    exit 1
}
Write-Host ""

# 4. Redis 연결 테스트
Write-Host "[4/6] Redis 연결 테스트..." -ForegroundColor Yellow
try {
    $redisTest = docker exec pulse-redis redis-cli PING 2>$null
    if ($redisTest -eq "PONG") {
        Write-Host "✓ Redis 연결 성공" -ForegroundColor Green
    } else {
        Write-Host "✗ Redis 연결 실패" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "✗ Redis 연결 실패" -ForegroundColor Red
    exit 1
}
Write-Host ""

# 5. Elasticsearch 연결 테스트
Write-Host "[5/6] Elasticsearch 연결 테스트..." -ForegroundColor Yellow
try {
    $esHealth = Invoke-RestMethod -Uri "http://localhost:9200/_cluster/health" -Method Get -ErrorAction Stop
    if ($esHealth.status -in @("green", "yellow")) {
        Write-Host "✓ Elasticsearch 연결 성공 (Status: $($esHealth.status))" -ForegroundColor Green
    } else {
        Write-Host "✗ Elasticsearch 상태 불량 (Status: $($esHealth.status))" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "✗ Elasticsearch 연결 실패" -ForegroundColor Red
    exit 1
}
Write-Host ""

# 6. API Health Check
Write-Host "[6/6] API Health Check..." -ForegroundColor Yellow
try {
    $apiHealth = Invoke-RestMethod -Uri "http://localhost:8082/health" -Method Get -ErrorAction Stop
    if ($apiHealth.status -eq "UP") {
        Write-Host "✓ API 정상 (Elasticsearch: $($apiHealth.elasticsearch), Redis: $($apiHealth.redis))" -ForegroundColor Green
    } else {
        Write-Host "✗ API 상태 불량" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "⚠ API가 실행되지 않았습니다. pulse-api를 시작하세요." -ForegroundColor Yellow
}
Write-Host ""

# 결과
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "✓ 통합 테스트 완료!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "다음 단계:" -ForegroundColor Yellow
Write-Host "1. pulse-core 시작: cd pulse-core && mvn spring-boot:run" -ForegroundColor White
Write-Host "2. pulse-alert 시작: cd pulse-alert && mvn spring-boot:run" -ForegroundColor White
Write-Host "3. pulse-api 시작: cd pulse-api && mvn spring-boot:run" -ForegroundColor White
Write-Host "4. pulse-dashboard 시작: cd pulse-dashboard && npm start" -ForegroundColor White
Write-Host ""
