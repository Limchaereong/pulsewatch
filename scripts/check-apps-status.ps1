# PulseWatch 애플리케이션 상태 확인 스크립트

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  PulseWatch 애플리케이션 상태 확인" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 포트 확인
$ports = @(
    @{Port=8080; Name="pulse-core"},
    @{Port=8081; Name="pulse-alert"},
    @{Port=8082; Name="pulse-api"},
    @{Port=3000; Name="pulse-dashboard"},
    @{Port=8083; Name="user-service"}
)

Write-Host "포트 사용 현황:" -ForegroundColor Yellow
Write-Host ""

$runningCount = 0

foreach ($app in $ports) {
    $connection = Get-NetTCPConnection -LocalPort $app.Port -ErrorAction SilentlyContinue
    
    if ($connection) {
        Write-Host "  ✓ $($app.Name) (포트 $($app.Port))" -ForegroundColor Green
        $runningCount++
    } else {
        Write-Host "  ✗ $($app.Name) (포트 $($app.Port)) - 실행 안됨" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "실행 중: $runningCount / $($ports.Count)" -ForegroundColor $(if ($runningCount -eq $ports.Count) { "Green" } else { "Yellow" })
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

if ($runningCount -eq 0) {
    Write-Host "⚠ 실행 중인 애플리케이션이 없습니다!" -ForegroundColor Red
    Write-Host ""
    Write-Host "애플리케이션을 실행하려면:" -ForegroundColor Yellow
    Write-Host "  1. pulse-core:   cd pulse-core && mvn spring-boot:run" -ForegroundColor White
    Write-Host "  2. pulse-alert:  cd pulse-alert && mvn spring-boot:run" -ForegroundColor White
    Write-Host "  3. pulse-api:    cd pulse-api && mvn spring-boot:run" -ForegroundColor White
    Write-Host "  4. pulse-dashboard: cd pulse-dashboard && npm start" -ForegroundColor White
    Write-Host "  5. user-service: cd user-service && mvn spring-boot:run" -ForegroundColor White
} elseif ($runningCount -lt $ports.Count) {
    Write-Host "⚠ 일부 애플리케이션만 실행 중입니다." -ForegroundColor Yellow
    Write-Host "실행되지 않은 애플리케이션을 확인하고 시작하세요." -ForegroundColor Yellow
} else {
    Write-Host "✓ 모든 애플리케이션이 실행 중입니다!" -ForegroundColor Green
}

Write-Host ""
