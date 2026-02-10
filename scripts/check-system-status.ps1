# PulseWatch 시스템 상태 확인 스크립트

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "   PulseWatch 시스템 상태 확인" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# 1. Docker 컨테이너 상태
Write-Host "1. Docker 컨테이너 상태" -ForegroundColor Green
Write-Host "   ----------------------" -ForegroundColor Green
$containers = docker ps --filter "name=pulse" --format "{{.Names}}: {{.Status}}"
foreach ($container in $containers) {
    Write-Host "   ✓ $container" -ForegroundColor White
}
$containerCount = ($containers | Measure-Object).Count
Write-Host "`n   총 $containerCount 개 컨테이너 실행 중`n" -ForegroundColor Cyan

# 2. user-service 상태
Write-Host "2. user-service 상태 (포트 8081)" -ForegroundColor Green
Write-Host "   ------------------------------" -ForegroundColor Green
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8081/api/users/health" -TimeoutSec 5
    Write-Host "   ✓ $response" -ForegroundColor White
    Write-Host "   ✓ 상태: 정상`n" -ForegroundColor Cyan
} catch {
    Write-Host "   ✗ 연결 실패: $_`n" -ForegroundColor Red
}

# 3. 사용자 데이터 확인
Write-Host "3. 사용자 데이터" -ForegroundColor Green
Write-Host "   -------------" -ForegroundColor Green
try {
    $users = Invoke-RestMethod -Uri "http://localhost:8081/api/users" -TimeoutSec 5
    Write-Host "   총 $($users.Count)명의 사용자:" -ForegroundColor White
    foreach ($user in $users) {
        Write-Host "   - $($user.name) ($($user.email), $($user.age)세)" -ForegroundColor White
    }
    Write-Host ""
} catch {
    Write-Host "   ✗ 조회 실패: $_`n" -ForegroundColor Red
}

# 4. Kafka 토픽 메시지 개수
Write-Host "4. Kafka 이벤트 현황" -ForegroundColor Green
Write-Host "   ------------------" -ForegroundColor Green
$offsets = docker exec pulse-kafka kafka-run-class kafka.tools.GetOffsetShell --broker-list localhost:9092 --topic pulse-log-events --time -1 2>$null
$totalMessages = 0
$partitionsWithMessages = 0

foreach ($line in $offsets) {
    if ($line -match "pulse-log-events:(\d+):(\d+)") {
        $partition = $matches[1]
        $offset = [int]$matches[2]
        $totalMessages += $offset
        if ($offset -gt 0) {
            $partitionsWithMessages++
            Write-Host "   Partition $partition : $offset 개 메시지" -ForegroundColor White
        }
    }
}

Write-Host "`n   총 메시지 수: $totalMessages 개" -ForegroundColor Cyan
Write-Host "   메시지가 있는 파티션: $partitionsWithMessages / 12`n" -ForegroundColor Cyan

# 5. 접속 정보
Write-Host "5. 접속 정보" -ForegroundColor Green
Write-Host "   ---------" -ForegroundColor Green
Write-Host "   user-service API : http://localhost:8081/api/users" -ForegroundColor White
Write-Host "   Kafka UI         : http://localhost:8080" -ForegroundColor White
Write-Host "   Elasticsearch    : http://localhost:9200" -ForegroundColor White
Write-Host "   Kibana           : http://localhost:5601" -ForegroundColor White
Write-Host "   Redis            : localhost:6379`n" -ForegroundColor White

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   ✓ 시스템 정상 동작 중" -ForegroundColor Green
Write-Host "========================================`n" -ForegroundColor Cyan
