# PulseWatch 통합 점검 스크립트

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  PulseWatch 통합 점검" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$ErrorCount = 0
$WarningCount = 0

# 1. 모듈 존재 확인
Write-Host "1. 모듈 존재 확인..." -ForegroundColor Yellow

$modules = @(
    "pulse-common",
    "pulse-producer",
    "pulse-core",
    "pulse-alert",
    "pulse-api",
    "pulse-dashboard",
    "user-service"
)

foreach ($module in $modules) {
    if (Test-Path $module) {
        Write-Host "  ✓ $module" -ForegroundColor Green
    } else {
        Write-Host "  ✗ $module (없음)" -ForegroundColor Red
        $ErrorCount++
    }
}

Write-Host ""

# 2. pom.xml 확인 (Java 모듈)
Write-Host "2. Maven 설정 확인..." -ForegroundColor Yellow

$mavenModules = @(
    "pulse-common",
    "pulse-producer",
    "pulse-core",
    "pulse-alert",
    "pulse-api",
    "user-service"
)

foreach ($module in $mavenModules) {
    $pomPath = "$module/pom.xml"
    if (Test-Path $pomPath) {
        Write-Host "  ✓ $module/pom.xml" -ForegroundColor Green
    } else {
        Write-Host "  ✗ $module/pom.xml (없음)" -ForegroundColor Red
        $ErrorCount++
    }
}

Write-Host ""

# 3. package.json 확인 (Node.js 모듈)
Write-Host "3. Node.js 설정 확인..." -ForegroundColor Yellow

if (Test-Path "pulse-dashboard/package.json") {
    Write-Host "  ✓ pulse-dashboard/package.json" -ForegroundColor Green
} else {
    Write-Host "  ✗ pulse-dashboard/package.json (없음)" -ForegroundColor Red
    $ErrorCount++
}

Write-Host ""

# 4. application.yml 확인
Write-Host "4. 애플리케이션 설정 확인..." -ForegroundColor Yellow

$configModules = @(
    @{Name="pulse-core"; Port=8080},
    @{Name="pulse-alert"; Port=8081},
    @{Name="pulse-api"; Port=8082}
)

foreach ($module in $configModules) {
    $configPath = "$($module.Name)/src/main/resources/application.yml"
    if (Test-Path $configPath) {
        $content = Get-Content $configPath -Raw
        if ($content -match "port:\s*$($module.Port)") {
            Write-Host "  ✓ $($module.Name) (포트: $($module.Port))" -ForegroundColor Green
        } else {
            Write-Host "  ⚠ $($module.Name) (포트 설정 확인 필요)" -ForegroundColor Yellow
            $WarningCount++
        }
    } else {
        Write-Host "  ✗ $($module.Name) (설정 파일 없음)" -ForegroundColor Red
        $ErrorCount++
    }
}

Write-Host ""

# 5. 의존성 확인
Write-Host "5. 모듈 의존성 확인..." -ForegroundColor Yellow

# pulse-producer → pulse-common
$producerPom = "pulse-producer/pom.xml"
if (Test-Path $producerPom) {
    $content = Get-Content $producerPom -Raw
    if ($content -match "pulse-common") {
        Write-Host "  ✓ pulse-producer → pulse-common" -ForegroundColor Green
    } else {
        Write-Host "  ✗ pulse-producer → pulse-common (의존성 없음)" -ForegroundColor Red
        $ErrorCount++
    }
}

# pulse-core → pulse-common
$corePom = "pulse-core/pom.xml"
if (Test-Path $corePom) {
    $content = Get-Content $corePom -Raw
    if ($content -match "pulse-common") {
        Write-Host "  ✓ pulse-core → pulse-common" -ForegroundColor Green
    } else {
        Write-Host "  ✗ pulse-core → pulse-common (의존성 없음)" -ForegroundColor Red
        $ErrorCount++
    }
}

# user-service → pulse-producer
$userPom = "user-service/pom.xml"
if (Test-Path $userPom) {
    $content = Get-Content $userPom -Raw
    if ($content -match "pulse-producer") {
        Write-Host "  ✓ user-service → pulse-producer" -ForegroundColor Green
    } else {
        Write-Host "  ✗ user-service → pulse-producer (의존성 없음)" -ForegroundColor Red
        $ErrorCount++
    }
}

Write-Host ""

# 6. 주요 클래스 파일 확인
Write-Host "6. 주요 클래스 파일 확인..." -ForegroundColor Yellow

$keyFiles = @(
    @{Path="pulse-common/src/main/java/com/pulsewatch/common/event/PulseEvent.java"; Name="PulseEvent"},
    @{Path="pulse-producer/src/main/java/com/pulsewatch/producer/filter/PulseEventFilter.java"; Name="PulseEventFilter"},
    @{Path="pulse-core/src/main/java/com/pulsewatch/core/consumer/EventConsumer.java"; Name="EventConsumer"},
    @{Path="pulse-core/src/main/java/com/pulsewatch/core/processor/EventProcessor.java"; Name="EventProcessor"},
    @{Path="pulse-alert/src/main/java/com/pulsewatch/alert/service/AlertService.java"; Name="AlertService"},
    @{Path="pulse-api/src/main/java/com/pulsewatch/api/controller/IncidentController.java"; Name="IncidentController"}
)

foreach ($file in $keyFiles) {
    if (Test-Path $file.Path) {
        Write-Host "  ✓ $($file.Name)" -ForegroundColor Green
    } else {
        Write-Host "  ✗ $($file.Name) (없음)" -ForegroundColor Red
        $ErrorCount++
    }
}

Write-Host ""

# 7. Frontend 파일 확인
Write-Host "7. Frontend 파일 확인..." -ForegroundColor Yellow

$frontendFiles = @(
    "pulse-dashboard/src/App.tsx",
    "pulse-dashboard/src/components/Dashboard/DashboardOverview.tsx",
    "pulse-dashboard/src/components/Incidents/IncidentList.tsx",
    "pulse-dashboard/src/services/api.ts",
    "pulse-dashboard/src/hooks/useWebSocket.ts"
)

foreach ($file in $frontendFiles) {
    if (Test-Path $file) {
        Write-Host "  ✓ $(Split-Path $file -Leaf)" -ForegroundColor Green
    } else {
        Write-Host "  ✗ $(Split-Path $file -Leaf) (없음)" -ForegroundColor Red
        $ErrorCount++
    }
}

Write-Host ""

# 8. Docker 설정 확인
Write-Host "8. Docker 설정 확인..." -ForegroundColor Yellow

$dockerFiles = @(
    "docker/docker-compose.yml",
    "docker/docker-compose.prod.yml",
    "pulse-core/Dockerfile",
    "pulse-alert/Dockerfile",
    "pulse-api/Dockerfile",
    "pulse-dashboard/Dockerfile"
)

foreach ($file in $dockerFiles) {
    if (Test-Path $file) {
        Write-Host "  ✓ $file" -ForegroundColor Green
    } else {
        Write-Host "  ✗ $file (없음)" -ForegroundColor Red
        $ErrorCount++
    }
}

Write-Host ""

# 9. Kubernetes 설정 확인
Write-Host "9. Kubernetes 설정 확인..." -ForegroundColor Yellow

$k8sFiles = @(
    "k8s/namespace.yaml",
    "k8s/pulse-core-deployment.yaml",
    "k8s/pulse-api-deployment.yaml",
    "k8s/pulse-dashboard-deployment.yaml",
    "k8s/ingress.yaml"
)

foreach ($file in $k8sFiles) {
    if (Test-Path $file) {
        Write-Host "  ✓ $file" -ForegroundColor Green
    } else {
        Write-Host "  ✗ $file (없음)" -ForegroundColor Red
        $ErrorCount++
    }
}

Write-Host ""

# 10. 문서 확인
Write-Host "10. 문서 확인..." -ForegroundColor Yellow

$docs = @(
    "README.md",
    "API_DOCUMENTATION.md",
    "OPERATIONS_GUIDE.md",
    "DEPLOYMENT_GUIDE.md",
    "PERFORMANCE_OPTIMIZATION_GUIDE.md"
)

foreach ($doc in $docs) {
    if (Test-Path $doc) {
        Write-Host "  ✓ $doc" -ForegroundColor Green
    } else {
        Write-Host "  ✗ $doc (없음)" -ForegroundColor Red
        $ErrorCount++
    }
}

Write-Host ""

# 결과 요약
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  점검 결과" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

if ($ErrorCount -eq 0 -and $WarningCount -eq 0) {
    Write-Host "✓ 모든 점검 항목 통과!" -ForegroundColor Green
    Write-Host ""
    Write-Host "다음 단계:" -ForegroundColor Yellow
    Write-Host "  1. 빌드: .\scripts\build-all.ps1" -ForegroundColor White
    Write-Host "  2. 인프라 시작: .\scripts\start-infrastructure.ps1" -ForegroundColor White
    Write-Host "  3. 애플리케이션 실행" -ForegroundColor White
} elseif ($ErrorCount -eq 0) {
    Write-Host "⚠ 경고: $WarningCount 개" -ForegroundColor Yellow
    Write-Host "  일부 설정을 확인해주세요." -ForegroundColor Yellow
} else {
    Write-Host "✗ 오류: $ErrorCount 개" -ForegroundColor Red
    Write-Host "✗ 경고: $WarningCount 개" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "오류를 수정한 후 다시 실행해주세요." -ForegroundColor Red
    exit 1
}

Write-Host ""
