# Error Spike 테스트 스크립트
# 존재하지 않는 사용자를 반복 조회하여 404 에러 발생

Write-Host "=== Error Spike Test Started ===" -ForegroundColor Cyan
Write-Host "Sending 20 requests to trigger 404 errors..." -ForegroundColor Yellow

for ($i = 1; $i -le 20; $i++) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8081/api/users/99999" -Method GET -ErrorAction SilentlyContinue
    } catch {
        # 404 에러 발생 (정상)
    }
    Write-Host "Request $i sent" -ForegroundColor Gray
    Start-Sleep -Milliseconds 500
}

Write-Host ""
Write-Host "=== Test Completed ===" -ForegroundColor Green
Write-Host "Check the dashboard for new incidents!" -ForegroundColor Yellow
Write-Host "Dashboard: http://localhost:3000" -ForegroundColor Cyan
