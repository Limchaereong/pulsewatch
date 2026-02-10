# PulseWatch 전체 빌드 스크립트

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  PulseWatch 전체 빌드" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$ErrorCount = 0
$StartTime = Get-Date

# 1. pulse-common 빌드
Write-Host "1. pulse-common 빌드 중..." -ForegroundColor Yellow
Push-Location pulse-common
try {
    mvn clean install -DskipTests
    if ($LASTEXITCODE -eq 0) {
        Write-Host "  ✓ pulse-common 빌드 성공" -ForegroundColor Green
    } else {
        Write-Host "  ✗ pulse-common 빌드 실패" -ForegroundColor Red
        $ErrorCount++
    }
} catch {
    Write-Host "  ✗ pulse-common 빌드 오류: $_" -ForegroundColor Red
    $ErrorCount++
} finally {
    Pop-Location
}
Write-Host ""

# 2. pulse-producer 빌드
Write-Host "2. pulse-producer 빌드 중..." -ForegroundColor Yellow
Push-Location pulse-producer
try {
    mvn clean install -DskipTests
    if ($LASTEXITCODE -eq 0) {
        Write-Host "  ✓ pulse-producer 빌드 성공" -ForegroundColor Green
    } else {
        Write-Host "  ✗ pulse-producer 빌드 실패" -ForegroundColor Red
        $ErrorCount++
    }
} catch {
    Write-Host "  ✗ pulse-producer 빌드 오류: $_" -ForegroundColor Red
    $ErrorCount++
} finally {
    Pop-Location
}
Write-Host ""

# 3. pulse-core 빌드
Write-Host "3. pulse-core 빌드 중..." -ForegroundColor Yellow
Push-Location pulse-core
try {
    mvn clean package -DskipTests
    if ($LASTEXITCODE -eq 0) {
        Write-Host "  ✓ pulse-core 빌드 성공" -ForegroundColor Green
    } else {
        Write-Host "  ✗ pulse-core 빌드 실패" -ForegroundColor Red
        $ErrorCount++
    }
} catch {
    Write-Host "  ✗ pulse-core 빌드 오류: $_" -ForegroundColor Red
    $ErrorCount++
} finally {
    Pop-Location
}
Write-Host ""

# 4. pulse-alert 빌드
Write-Host "4. pulse-alert 빌드 중..." -ForegroundColor Yellow
Push-Location pulse-alert
try {
    mvn clean package -DskipTests
    if ($LASTEXITCODE -eq 0) {
        Write-Host "  ✓ pulse-alert 빌드 성공" -ForegroundColor Green
    } else {
        Write-Host "  ✗ pulse-alert 빌드 실패" -ForegroundColor Red
        $ErrorCount++
    }
} catch {
    Write-Host "  ✗ pulse-alert 빌드 오류: $_" -ForegroundColor Red
    $ErrorCount++
} finally {
    Pop-Location
}
Write-Host ""

# 5. pulse-api 빌드
Write-Host "5. pulse-api 빌드 중..." -ForegroundColor Yellow
Push-Location pulse-api
try {
    mvn clean package -DskipTests
    if ($LASTEXITCODE -eq 0) {
        Write-Host "  ✓ pulse-api 빌드 성공" -ForegroundColor Green
    } else {
        Write-Host "  ✗ pulse-api 빌드 실패" -ForegroundColor Red
        $ErrorCount++
    }
} catch {
    Write-Host "  ✗ pulse-api 빌드 오류: $_" -ForegroundColor Red
    $ErrorCount++
} finally {
    Pop-Location
}
Write-Host ""

# 6. user-service 빌드
Write-Host "6. user-service 빌드 중..." -ForegroundColor Yellow
Push-Location user-service
try {
    mvn clean package -DskipTests
    if ($LASTEXITCODE -eq 0) {
        Write-Host "  ✓ user-service 빌드 성공" -ForegroundColor Green
    } else {
        Write-Host "  ✗ user-service 빌드 실패" -ForegroundColor Red
        $ErrorCount++
    }
} catch {
    Write-Host "  ✗ user-service 빌드 오류: $_" -ForegroundColor Red
    $ErrorCount++
} finally {
    Pop-Location
}
Write-Host ""

# 7. pulse-dashboard 빌드
Write-Host "7. pulse-dashboard 빌드 중..." -ForegroundColor Yellow
Push-Location pulse-dashboard
try {
    # node_modules가 없으면 npm install
    if (-not (Test-Path "node_modules")) {
        Write-Host "  npm install 실행 중..." -ForegroundColor Cyan
        npm install
        if ($LASTEXITCODE -ne 0) {
            Write-Host "  ✗ npm install 실패" -ForegroundColor Red
            $ErrorCount++
            Pop-Location
            continue
        }
    }
    
    # 빌드
    npm run build
    if ($LASTEXITCODE -eq 0) {
        Write-Host "  ✓ pulse-dashboard 빌드 성공" -ForegroundColor Green
    } else {
        Write-Host "  ✗ pulse-dashboard 빌드 실패" -ForegroundColor Red
        $ErrorCount++
    }
} catch {
    Write-Host "  ✗ pulse-dashboard 빌드 오류: $_" -ForegroundColor Red
    $ErrorCount++
} finally {
    Pop-Location
}
Write-Host ""

# 빌드 시간 계산
$EndTime = Get-Date
$Duration = $EndTime - $StartTime
$Minutes = [math]::Floor($Duration.TotalMinutes)
$Seconds = $Duration.Seconds

# 결과 요약
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  빌드 결과" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

if ($ErrorCount -eq 0) {
    Write-Host "✓ 모든 모듈 빌드 성공!" -ForegroundColor Green
    Write-Host "  소요 시간: $Minutes 분 $Seconds 초" -ForegroundColor White
    Write-Host ""
    Write-Host "다음 단계:" -ForegroundColor Yellow
    Write-Host "  1. 인프라 시작: .\scripts\start-infrastructure.ps1" -ForegroundColor White
    Write-Host "  2. 애플리케이션 실행" -ForegroundColor White
    Write-Host ""
    Write-Host "실행 순서:" -ForegroundColor Yellow
    Write-Host "  1. pulse-core:   cd pulse-core && mvn spring-boot:run" -ForegroundColor White
    Write-Host "  2. pulse-alert:  cd pulse-alert && mvn spring-boot:run" -ForegroundColor White
    Write-Host "  3. pulse-api:    cd pulse-api && mvn spring-boot:run" -ForegroundColor White
    Write-Host "  4. pulse-dashboard: cd pulse-dashboard && npm start" -ForegroundColor White
    Write-Host "  5. user-service: cd user-service && mvn spring-boot:run" -ForegroundColor White
} else {
    Write-Host "✗ $ErrorCount 개 모듈 빌드 실패" -ForegroundColor Red
    Write-Host "  소요 시간: $Minutes 분 $Seconds 초" -ForegroundColor White
    Write-Host ""
    Write-Host "오류를 수정한 후 다시 빌드해주세요." -ForegroundColor Red
    exit 1
}

Write-Host ""
