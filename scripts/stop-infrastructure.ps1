# PulseWatch 인프라 중지 스크립트 (Windows)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Stopping PulseWatch Infrastructure" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Stopping Docker Compose..." -ForegroundColor Yellow
Set-Location docker
docker-compose down

if ($LASTEXITCODE -ne 0) {
    Write-Host "✗ Failed to stop Docker Compose" -ForegroundColor Red
    Set-Location ..
    exit 1
}

Set-Location ..

Write-Host "✓ Docker Compose stopped" -ForegroundColor Green
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Infrastructure Stopped Successfully!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
