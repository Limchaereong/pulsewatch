# Error Spike Test - Port 8084
Write-Host "Sending 20 requests to user-service (port 8084)..." -ForegroundColor Yellow

for ($i = 1; $i -le 20; $i++) {
    try {
        Invoke-WebRequest -Uri "http://localhost:8084/api/users/99999" -Method GET -ErrorAction SilentlyContinue | Out-Null
    } catch {
        # Expected 404
    }
    Write-Host "Request $i sent"
    Start-Sleep -Milliseconds 500
}

Write-Host "Done! Check dashboard at http://localhost:3000" -ForegroundColor Green
