# PulseWatch 테스트 커버리지 리포트 생성

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "테스트 커버리지 리포트 생성" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$modules = @("pulse-common", "pulse-producer", "pulse-core", "pulse-alert", "pulse-api")
$coverageResults = @()

foreach ($module in $modules) {
    Write-Host "[$module] 커버리지 분석 중..." -ForegroundColor Yellow
    
    Set-Location $module
    
    # JaCoCo 플러그인으로 커버리지 리포트 생성
    mvn clean test jacoco:report -q 2>$null
    
    if ($LASTEXITCODE -eq 0) {
        # 커버리지 결과 파일 확인
        $reportPath = "target/site/jacoco/index.html"
        
        if (Test-Path $reportPath) {
            Write-Host "  ✓ 리포트 생성 완료: $module/$reportPath" -ForegroundColor Green
            
            # CSV 파일에서 커버리지 퍼센트 추출
            $csvPath = "target/site/jacoco/jacoco.csv"
            if (Test-Path $csvPath) {
                $csv = Import-Csv $csvPath
                $totalInstructions = ($csv | Measure-Object -Property INSTRUCTION_COVERED -Sum).Sum + ($csv | Measure-Object -Property INSTRUCTION_MISSED -Sum).Sum
                $coveredInstructions = ($csv | Measure-Object -Property INSTRUCTION_COVERED -Sum).Sum
                
                if ($totalInstructions -gt 0) {
                    $coverage = [math]::Round(($coveredInstructions / $totalInstructions) * 100, 2)
                    Write-Host "  커버리지: $coverage%" -ForegroundColor $(if ($coverage -ge 80) { 'Green' } elseif ($coverage -ge 60) { 'Yellow' } else { 'Red' })
                    
                    $coverageResults += [PSCustomObject]@{
                        Module = $module
                        Coverage = $coverage
                        Status = if ($coverage -ge 80) { "✓" } else { "✗" }
                    }
                }
            }
        } else {
            Write-Host "  ⚠ 리포트 파일을 찾을 수 없습니다" -ForegroundColor Yellow
        }
    } else {
        Write-Host "  ✗ 테스트 실행 실패" -ForegroundColor Red
    }
    
    Set-Location ..
    Write-Host ""
}

# 결과 요약
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "커버리지 요약" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$coverageResults | Format-Table -AutoSize

$avgCoverage = [math]::Round(($coverageResults | Measure-Object -Property Coverage -Average).Average, 2)

Write-Host ""
Write-Host "평균 커버리지: $avgCoverage%" -ForegroundColor $(if ($avgCoverage -ge 80) { 'Green' } elseif ($avgCoverage -ge 60) { 'Yellow' } else { 'Red' })
Write-Host ""

if ($avgCoverage -ge 80) {
    Write-Host "✓ 커버리지 목표 달성! (목표: 80%)" -ForegroundColor Green
} else {
    Write-Host "⚠ 커버리지 목표 미달 (목표: 80%, 현재: $avgCoverage%)" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "상세 리포트 위치:" -ForegroundColor Yellow
foreach ($module in $modules) {
    Write-Host "  $module/target/site/jacoco/index.html" -ForegroundColor White
}
Write-Host ""
