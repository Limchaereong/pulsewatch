# PulseWatch End-to-End 테스트 스크립트

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "PulseWatch E2E 테스트" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$testPassed = $true

# 1. 테스트 이벤트 생성 및 전송
Write-Host "[1/5] 테스트 이벤트 생성 및 Kafka 전송..." -ForegroundColor Yellow

$testEvents = @()
for ($i = 1; $i -le 10; $i++) {
    $event = @{
        eventId = "e2e-test-$(Get-Date -Format 'yyyyMMddHHmmss')-$i"
        eventTime = (Get-Date).ToUniversalTime().ToString("o")
        serviceId = "e2e-test-service"
        nodeId = "e2e-test-node"
        eventType = "LOG"
        apiName = "/api/users"
        statusCode = 500
        latency = 2000
        errorCode = "INTERNAL_ERROR"
    }
    $testEvents += $event
    
    $eventJson = ($event | ConvertTo-Json -Compress) -replace '"', '\"'
    docker exec pulse-kafka-1 bash -c "echo '$eventJson' | kafka-console-producer --bootstrap-server localhost:9092 --topic pulse-log-events" 2>$null | Out-Null
}

Write-Host "✓ 10개 테스트 이벤트 전송 완료" -ForegroundColor Green
Write-Host ""

# 2. Stream Processor 처리 대기
Write-Host "[2/5] Stream Processor 처리 대기 (10초)..." -ForegroundColor Yellow
Start-Sleep -Seconds 10
Write-Host "✓ 대기 완료" -ForegroundColor Green
Write-Host ""

# 3. Elasticsearch에서 Incident 확인
Write-Host "[3/5] Elasticsearch에서 Incident 확인..." -ForegroundColor Yellow

try {
    $searchQuery = @{
        query = @{
            match = @{
                serviceId = "e2e-test-service"
            }
        }
    } | ConvertTo-Json

    $searchResult = Invoke-RestMethod -Uri "http://localhost:9200/pulse-incidents-*/_search" -Method Post -Body $searchQuery -ContentType "application/json" -ErrorAction Stop
    
    $incidentCount = $searchResult.hits.total.value
    
    if ($incidentCount -gt 0) {
        Write-Host "✓ Elasticsearch에서 $incidentCount 개 Incident 발견" -ForegroundColor Green
    } else {
        Write-Host "⚠ Elasticsearch에서 Incident를 찾을 수 없습니다" -ForegroundColor Yellow
        Write-Host "  (pulse-core가 실행 중인지 확인하세요)" -ForegroundColor Yellow
        $testPassed = $false
    }
} catch {
    Write-Host "✗ Elasticsearch 조회 실패: $($_.Exception.Message)" -ForegroundColor Red
    $testPassed = $false
}
Write-Host ""

# 4. API를 통한 Incident 조회
Write-Host "[4/5] API를 통한 Incident 조회..." -ForegroundColor Yellow

try {
    $apiResult = Invoke-RestMethod -Uri "http://localhost:8082/api/incidents?serviceId=e2e-test-service&size=10" -Method Get -ErrorAction Stop
    
    $apiIncidentCount = $apiResult.totalElements
    
    if ($apiIncidentCount -gt 0) {
        Write-Host "✓ API에서 $apiIncidentCount 개 Incident 조회 성공" -ForegroundColor Green
        
        # 첫 번째 Incident 상세 정보 출력
        if ($apiResult.content.Count -gt 0) {
            $firstIncident = $apiResult.content[0]
            Write-Host "  Incident ID: $($firstIncident.incidentId)" -ForegroundColor Gray
            Write-Host "  Severity: $($firstIncident.severity)" -ForegroundColor Gray
            Write-Host "  Pattern: $($firstIncident.patternType)" -ForegroundColor Gray
        }
    } else {
        Write-Host "⚠ API에서 Incident를 찾을 수 없습니다" -ForegroundColor Yellow
        $testPassed = $false
    }
} catch {
    Write-Host "✗ API 조회 실패: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "  (pulse-api가 실행 중인지 확인하세요)" -ForegroundColor Yellow
    $testPassed = $false
}
Write-Host ""

# 5. Dashboard 데이터 확인
Write-Host "[5/5] Dashboard 데이터 확인..." -ForegroundColor Yellow

try {
    $dashboardData = Invoke-RestMethod -Uri "http://localhost:8082/api/dashboard/overview" -Method Get -ErrorAction Stop
    
    Write-Host "✓ Dashboard 데이터 조회 성공" -ForegroundColor Green
    Write-Host "  Open Incidents: $($dashboardData.openIncidents)" -ForegroundColor Gray
    Write-Host "  Critical: $($dashboardData.criticalIncidents)" -ForegroundColor Gray
    Write-Host "  High: $($dashboardData.highIncidents)" -ForegroundColor Gray
} catch {
    Write-Host "✗ Dashboard 데이터 조회 실패: $($_.Exception.Message)" -ForegroundColor Red
    $testPassed = $false
}
Write-Host ""

# 결과
Write-Host "========================================" -ForegroundColor Cyan
if ($testPassed) {
    Write-Host "✓ E2E 테스트 성공!" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "전체 데이터 플로우 검증 완료:" -ForegroundColor Green
    Write-Host "  1. Kafka 이벤트 전송 ✓" -ForegroundColor White
    Write-Host "  2. Stream Processor 처리 ✓" -ForegroundColor White
    Write-Host "  3. Elasticsearch 저장 ✓" -ForegroundColor White
    Write-Host "  4. API 조회 ✓" -ForegroundColor White
    Write-Host "  5. Dashboard 표시 ✓" -ForegroundColor White
    Write-Host ""
    exit 0
} else {
    Write-Host "✗ E2E 테스트 실패" -ForegroundColor Red
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "다음을 확인하세요:" -ForegroundColor Yellow
    Write-Host "  1. 인프라가 실행 중인지 (start-infrastructure.ps1)" -ForegroundColor White
    Write-Host "  2. pulse-core가 실행 중인지" -ForegroundColor White
    Write-Host "  3. pulse-api가 실행 중인지" -ForegroundColor White
    Write-Host ""
    exit 1
}
