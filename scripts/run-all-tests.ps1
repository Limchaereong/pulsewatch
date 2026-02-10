# PulseWatch 전체 테스트 실행 스크립트

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "PulseWatch 전체 테스트 시작" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$ErrorCount = 0
$SuccessCount = 0

# 1. pulse-common 테스트
Write-Host "[1/5] pulse-common 테스트 실행..." -ForegroundColor Yellow
Set-Location pulse-common
$result = mvn test -q
if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ pulse-common 테스트 성공" -ForegroundColor Green
    $SuccessCount++
} else {
    Write-Host "✗ pulse-common 테스트 실패" -ForegroundColor Red
    $ErrorCount++
}
Set-Location ..
Write-Host ""

# 2. pulse-producer 테스트
Write-Host "[2/5] pulse-producer 테스트 실행..." -ForegroundColor Yellow
Set-Location pulse-producer
$result = mvn test -q
if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ pulse-producer 테스트 성공" -ForegroundColor Green
    $SuccessCount++
} else {
    Write-Host "✗ pulse-producer 테스트 실패" -ForegroundColor Red
    $ErrorCount++
}
Set-Location ..
Write-Host ""

# 3. pulse-core 테스트
Write-Host "[3/5] pulse-core 테스트 실행..." -ForegroundColor Yellow
Set-Location pulse-core
$result = mvn test -q
if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ pulse-core 테스트 성공" -ForegroundColor Green
    $SuccessCount++
} else {
    Write-Host "✗ pulse-core 테스트 실패" -ForegroundColor Red
    $ErrorCount++
}
Set-Location ..
Write-Host ""

# 4. pulse-alert 테스트
Write-Host "[4/5] pulse-alert 테스트 실행..." -ForegroundColor Yellow
Set-Location pulse-alert
$result = mvn test -q
if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ pulse-alert 테스트 성공" -ForegroundColor Green
    $SuccessCount++
} else {
    Write-Host "✗ pulse-alert 테스트 실패" -ForegroundColor Red
    $ErrorCount++
}
Set-Location ..
Write-Host ""

# 5. pulse-api 테스트
Write-Host "[5/5] pulse-api 테스트 실행..." -ForegroundColor Yellow
Set-Location pulse-api
$result = mvn test -q
if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ pulse-api 테스트 성공" -ForegroundColor Green
    $SuccessCount++
} else {
    Write-Host "✗ pulse-api 테스트 실패" -ForegroundColor Red
    $ErrorCount++
}
Set-Location ..
Write-Host ""

# 결과 요약
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "테스트 결과 요약" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "성공: $SuccessCount / 5" -ForegroundColor Green
Write-Host "실패: $ErrorCount / 5" -ForegroundColor Red
Write-Host ""

if ($ErrorCount -eq 0) {
    Write-Host "✓ 모든 테스트 통과!" -ForegroundColor Green
    exit 0
} else {
    Write-Host "✗ 일부 테스트 실패" -ForegroundColor Red
    exit 1
}
