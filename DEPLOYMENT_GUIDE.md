# PulseWatch 배포 가이드

## 목차
1. [배포 아키텍처](#배포-아키텍처)
2. [사전 요구사항](#사전-요구사항)
3. [Docker 배포](#docker-배포)
4. [Kubernetes 배포](#kubernetes-배포)
5. [환경 변수 설정](#환경-변수-설정)
6. [배포 검증](#배포-검증)
7. [롤백 절차](#롤백-절차)

## 배포 아키텍처

### 프로덕션 환경 구성

```
┌─────────────────────────────────────────────────────────┐
│                    Load Balancer                         │
└─────────────────────────────────────────────────────────┘
                          │
        ┌─────────────────┼─────────────────┐
        │                 │                 │
┌───────▼──────┐  ┌──────▼──────┐  ┌──────▼──────┐
│ pulse-api    │  │ pulse-api   │  │ pulse-api   │
│ (Pod 1)      │  │ (Pod 2)     │  │ (Pod 3)     │
└──────────────┘  └─────────────┘  └─────────────┘
        │                 │                 │
        └─────────────────┼─────────────────┘
                          │
        ┌─────────────────┼─────────────────┐
        │                 │                 │
┌───────▼──────┐  ┌──────▼──────┐  ┌──────▼──────┐
│ pulse-core   │  │ pulse-core  │  │ pulse-core  │
│ (Pod 1)      │  │ (Pod 2)     │  │ (Pod 3)     │
└──────────────┘  └─────────────┘  └─────────────┘
        │                 │                 │
        └─────────────────┼─────────────────┘
                          │
        ┌─────────────────┼─────────────────┐
        │                 │                 │
┌───────▼──────┐  ┌──────▼──────┐  ┌──────▼──────┐
│ Kafka        │  │ Redis       │  │Elasticsearch│
│ (3 Brokers)  │  │ (Cluster)   │  │ (3 Nodes)   │
└──────────────┘  └─────────────┘  └─────────────┘
```

## 사전 요구사항

### 개발 환경
- **JDK**: 17 이상
- **Node.js**: 18 이상
- **Maven**: 3.8 이상
- **Docker**: 20.10 이상
- **Docker Compose**: 2.0 이상

### 프로덕션 환경
- **Kubernetes**: 1.24 이상
- **Helm**: 3.0 이상 (선택)
- **kubectl**: 최신 버전

### 리소스 요구사항

#### 최소 사양
- **CPU**: 8 cores
- **Memory**: 16GB
- **Disk**: 100GB SSD

#### 권장 사양
- **CPU**: 16 cores
- **Memory**: 32GB
- **Disk**: 500GB SSD

## Docker 배포

### 1. Docker 이미지 빌드

#### pulse-core 빌드
```powershell
cd pulse-core
mvn clean package -DskipTests
docker build -t pulsewatch/pulse-core:1.0.0 .
```

#### pulse-alert 빌드
```powershell
cd pulse-alert
mvn clean package -DskipTests
docker build -t pulsewatch/pulse-alert:1.0.0 .
```

#### pulse-api 빌드
```powershell
cd pulse-api
mvn clean package -DskipTests
docker build -t pulsewatch/pulse-api:1.0.0 .
```

#### pulse-dashboard 빌드
```powershell
cd pulse-dashboard
npm run build
docker build -t pulsewatch/pulse-dashboard:1.0.0 .
```

### 2. Docker Compose로 배포

#### docker-compose.prod.yml 사용
```powershell
# 프로덕션 환경 시작
docker-compose -f docker/docker-compose.prod.yml up -d

# 로그 확인
docker-compose -f docker/docker-compose.prod.yml logs -f

# 상태 확인
docker-compose -f docker/docker-compose.prod.yml ps
```

#### 개별 서비스 재시작
```powershell
# pulse-core 재시작
docker-compose -f docker/docker-compose.prod.yml restart pulse-core

# pulse-api 재시작
docker-compose -f docker/docker-compose.prod.yml restart pulse-api
```

### 3. Docker 이미지 레지스트리 푸시

```powershell
# Docker Hub에 푸시
docker tag pulsewatch/pulse-core:1.0.0 yourusername/pulse-core:1.0.0
docker push yourusername/pulse-core:1.0.0

# 또는 Private Registry에 푸시
docker tag pulsewatch/pulse-core:1.0.0 registry.example.com/pulse-core:1.0.0
docker push registry.example.com/pulse-core:1.0.0
```

## Kubernetes 배포

### 1. Namespace 생성

```bash
kubectl create namespace pulsewatch
kubectl config set-context --current --namespace=pulsewatch
```

### 2. ConfigMap 생성

```bash
kubectl apply -f k8s/configmap.yaml
```

### 3. Secret 생성

```bash
# Slack Webhook URL
kubectl create secret generic slack-webhook \
  --from-literal=url='https://hooks.slack.com/services/YOUR/WEBHOOK/URL'

# Email 설정
kubectl create secret generic email-config \
  --from-literal=username='your-email@example.com' \
  --from-literal=password='your-password'
```

### 4. 인프라 배포

#### Kafka 배포
```bash
kubectl apply -f k8s/kafka/
```

#### Redis 배포
```bash
kubectl apply -f k8s/redis/
```

#### Elasticsearch 배포
```bash
kubectl apply -f k8s/elasticsearch/
```

### 5. 애플리케이션 배포

#### pulse-core 배포
```bash
kubectl apply -f k8s/pulse-core/
```

#### pulse-alert 배포
```bash
kubectl apply -f k8s/pulse-alert/
```

#### pulse-api 배포
```bash
kubectl apply -f k8s/pulse-api/
```

#### pulse-dashboard 배포
```bash
kubectl apply -f k8s/pulse-dashboard/
```

### 6. Ingress 설정

```bash
kubectl apply -f k8s/ingress.yaml
```

### 7. 배포 상태 확인

```bash
# Pod 상태 확인
kubectl get pods

# Service 상태 확인
kubectl get services

# Deployment 상태 확인
kubectl get deployments

# 로그 확인
kubectl logs -f deployment/pulse-core
```

## 환경 변수 설정

### pulse-core 환경 변수

```yaml
env:
  - name: SPRING_PROFILES_ACTIVE
    value: "production"
  - name: KAFKA_BOOTSTRAP_SERVERS
    value: "kafka-1:9092,kafka-2:9092,kafka-3:9092"
  - name: REDIS_HOST
    value: "redis"
  - name: REDIS_PORT
    value: "6379"
  - name: ELASTICSEARCH_HOST
    value: "elasticsearch"
  - name: ELASTICSEARCH_PORT
    value: "9200"
  - name: JAVA_OPTS
    value: "-Xms2g -Xmx4g -XX:+UseG1GC"
```

### pulse-api 환경 변수

```yaml
env:
  - name: SPRING_PROFILES_ACTIVE
    value: "production"
  - name: REDIS_HOST
    value: "redis"
  - name: ELASTICSEARCH_HOST
    value: "elasticsearch"
  - name: CORS_ALLOWED_ORIGINS
    value: "https://pulsewatch.example.com"
  - name: JAVA_OPTS
    value: "-Xms1g -Xmx2g -XX:+UseG1GC"
```

### pulse-dashboard 환경 변수

```yaml
env:
  - name: REACT_APP_API_URL
    value: "https://api.pulsewatch.example.com"
  - name: REACT_APP_WS_URL
    value: "wss://api.pulsewatch.example.com/ws"
```

## 배포 검증

### 1. Health Check

```bash
# pulse-api Health Check
curl http://localhost:8082/health

# Kafka Health Check
curl http://localhost:8082/health/kafka

# Redis Health Check
curl http://localhost:8082/health/redis

# Elasticsearch Health Check
curl http://localhost:8082/health/elasticsearch
```

### 2. 기능 테스트

```bash
# Incident 목록 조회
curl http://localhost:8082/api/incidents

# Dashboard 조회
curl http://localhost:8082/api/dashboard/overview

# WebSocket 연결 테스트
wscat -c ws://localhost:8082/ws
```

### 3. 성능 테스트

```bash
# Apache Bench로 부하 테스트
ab -n 1000 -c 10 http://localhost:8082/api/incidents

# 결과 확인
# Requests per second: > 100
# Time per request: < 100ms
```

### 4. 로그 확인

```bash
# Kubernetes 로그
kubectl logs -f deployment/pulse-core --tail=100

# Docker 로그
docker logs pulse-core -f --tail=100
```

## 롤백 절차

### Docker Compose 롤백

```powershell
# 이전 버전으로 롤백
docker-compose -f docker/docker-compose.prod.yml down
docker-compose -f docker/docker-compose.prod.yml up -d
```

### Kubernetes 롤백

```bash
# Deployment 롤백
kubectl rollout undo deployment/pulse-core

# 특정 리비전으로 롤백
kubectl rollout undo deployment/pulse-core --to-revision=2

# 롤백 상태 확인
kubectl rollout status deployment/pulse-core

# 롤백 히스토리 확인
kubectl rollout history deployment/pulse-core
```

## 모니터링 설정

### Prometheus 메트릭 수집

```yaml
# prometheus-config.yaml
scrape_configs:
  - job_name: 'pulse-core'
    static_configs:
      - targets: ['pulse-core:8080']
    metrics_path: '/actuator/prometheus'
  
  - job_name: 'pulse-api'
    static_configs:
      - targets: ['pulse-api:8082']
    metrics_path: '/actuator/prometheus'
```

### Grafana 대시보드

```bash
# Grafana 접속
http://localhost:3001

# 대시보드 Import
# Dashboard ID: 12345 (PulseWatch Dashboard)
```

## 보안 설정

### 1. TLS/SSL 설정

```yaml
# ingress.yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: pulsewatch-ingress
  annotations:
    cert-manager.io/cluster-issuer: "letsencrypt-prod"
spec:
  tls:
  - hosts:
    - pulsewatch.example.com
    secretName: pulsewatch-tls
  rules:
  - host: pulsewatch.example.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: pulse-dashboard
            port:
              number: 80
```

### 2. Network Policy

```yaml
# network-policy.yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: pulse-core-policy
spec:
  podSelector:
    matchLabels:
      app: pulse-core
  policyTypes:
  - Ingress
  - Egress
  ingress:
  - from:
    - podSelector:
        matchLabels:
          app: pulse-api
  egress:
  - to:
    - podSelector:
        matchLabels:
          app: kafka
    - podSelector:
        matchLabels:
          app: redis
    - podSelector:
        matchLabels:
          app: elasticsearch
```

## 스케일링

### 수평 스케일링 (HPA)

```yaml
# hpa.yaml
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: pulse-core-hpa
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: pulse-core
  minReplicas: 3
  maxReplicas: 10
  metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        type: Utilization
        averageUtilization: 70
  - type: Resource
    resource:
      name: memory
      target:
        type: Utilization
        averageUtilization: 80
```

### 수동 스케일링

```bash
# Replica 수 증가
kubectl scale deployment pulse-core --replicas=5

# 현재 Replica 수 확인
kubectl get deployment pulse-core
```

## 트러블슈팅

### Pod가 시작되지 않는 경우

```bash
# Pod 상태 확인
kubectl describe pod <pod-name>

# 로그 확인
kubectl logs <pod-name>

# 이벤트 확인
kubectl get events --sort-by=.metadata.creationTimestamp
```

### 메모리 부족 (OOMKilled)

```yaml
# resources 증가
resources:
  requests:
    memory: "2Gi"
    cpu: "1000m"
  limits:
    memory: "4Gi"
    cpu: "2000m"
```

### 연결 실패

```bash
# Service 확인
kubectl get svc

# Endpoint 확인
kubectl get endpoints

# DNS 확인
kubectl run -it --rm debug --image=busybox --restart=Never -- nslookup kafka
```

## 배포 체크리스트

### 배포 전
- [ ] 코드 리뷰 완료
- [ ] 단위 테스트 통과
- [ ] 통합 테스트 통과
- [ ] 성능 테스트 통과
- [ ] 보안 스캔 완료
- [ ] 백업 완료

### 배포 중
- [ ] 배포 스크립트 실행
- [ ] Health Check 통과
- [ ] 로그 확인
- [ ] 메트릭 확인

### 배포 후
- [ ] 기능 테스트
- [ ] 성능 모니터링
- [ ] 에러 로그 확인
- [ ] 사용자 피드백 수집

## 지원

문의사항이 있으시면 sa990422@gmail.com으로 연락주세요.

## 추가 문서

- [운영 가이드](./OPERATIONS_GUIDE.md)
- [API 문서](./API_DOCUMENTATION.md)
- [성능 최적화 가이드](./PERFORMANCE_OPTIMIZATION_GUIDE.md)

