# PulseWatch

실시간 마이크로서비스 모니터링 및 이상 패턴 감지 시스템

## 프로젝트 소개

PulseWatch는 Kafka 기반의 이벤트 스트림 처리를 통해 마이크로서비스 환경에서 발생하는 이상 패턴을 실시간으로 감지하고 알림을 제공하는 시스템입니다.

### 주요 기능

- 실시간 이벤트 수집 및 처리 (Kafka 기반)
- Sliding Window 기반 스트림 프로세싱
- 다양한 이상 패턴 자동 감지 (Error Spike, Latency Degradation 등)
- Elasticsearch를 활용한 대용량 로그 저장 및 검색
- 실시간 모니터링 대시보드

## 기술 스택

### Backend
- Java 17
- Spring Boot 3.1.5
- Spring Kafka
- Redis 7.x
- Elasticsearch 8.x

### Frontend
- React 18
- TypeScript
- Redux Toolkit
- Recharts

### Infrastructure
- Docker & Docker Compose
- Kubernetes
- Kafka 3.x
- Zookeeper

## 아키텍처

```
[Microservices] 
    ↓ (HTTP Events)
[pulse-producer] 
    ↓ (Kafka)
[pulse-core] (Stream Processing)
    ↓ (Kafka)
[pulse-alert] → [Elasticsearch]
    ↓
[pulse-api] ← [pulse-dashboard]
```

### 주요 컴포넌트

**pulse-producer**: 마이크로서비스에 통합되는 이벤트 수집 라이브러리

**pulse-core**: Kafka 스트림 처리 및 패턴 감지 엔진

**pulse-alert**: 알림 전송 및 Elasticsearch 저장

**pulse-api**: REST API 서버

**pulse-dashboard**: 실시간 모니터링 웹 대시보드

## 핵심 구현

### 1. Kafka 기반 이벤트 처리

파티셔닝 전략을 통한 효율적인 이벤트 분산 처리

```yaml
batch-size: 16384
linger-ms: 10
compression-type: snappy
```

### 2. Sliding Window 스트림 프로세싱

1분 윈도우, 10초 슬라이드 방식으로 실시간 메트릭 집계

```yaml
window-size: 60s
slide-interval: 10s
```

### 3. 이상 패턴 감지

- Error Spike Detection: 에러율 급증 감지
- Latency Degradation: 응답 시간 지연 감지
- Throughput Drop: 처리량 감소 감지
- Cascading Failure: 연쇄 장애 감지

### 4. Redis 기반 중복 제거

동일한 이슈에 대한 중복 알림 방지

```yaml
deduplication-window: 30분
key-format: serviceId:apiName:patternType
```

## 시작하기

### 사전 요구사항

- Java 17+
- Docker & Docker Compose
- Maven 3.6+
- Node.js 18+ (대시보드)

### 인프라 실행

```bash
cd docker
docker-compose up -d
```

### 애플리케이션 빌드

```bash
# 전체 빌드
mvn clean install -DskipTests

# 개별 모듈 빌드
cd pulse-core
mvn clean package
```

### 실행

```bash
# pulse-core
java -jar pulse-core/target/pulse-core-1.0.0.jar

# pulse-alert
java -jar pulse-alert/target/pulse-alert-1.0.0.jar

# pulse-api
java -jar pulse-api/target/pulse-api-1.0.0.jar

# pulse-dashboard
cd pulse-dashboard
npm install
npm start
```

### 접속

- Dashboard: http://localhost:3000
- API: http://localhost:8082
- Elasticsearch: http://localhost:9200
- Kibana: http://localhost:9601

## 프로젝트 구조

```
pulsewatch/
├── pulse-common/          # 공통 모델 및 유틸리티
├── pulse-producer/        # 이벤트 수집 라이브러리
├── pulse-core/            # 스트림 프로세싱 엔진
├── pulse-alert/           # 알림 및 저장
├── pulse-api/             # REST API
├── pulse-dashboard/       # 모니터링 대시보드
├── user-service/          # 데모 마이크로서비스
├── docker/                # Docker 설정
├── k8s/                   # Kubernetes 매니페스트
└── scripts/               # 유틸리티 스크립트
```

## 설정

### Kafka 설정

`pulse-core/src/main/resources/application.yml`

```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: pulse-stream-processor
```

### Elasticsearch 설정

`pulse-alert/src/main/resources/application.yml`

```yaml
spring:
  elasticsearch:
    uris: http://localhost:9200
```

## 테스트

```bash
# 단위 테스트
mvn test

# 통합 테스트
./scripts/integration-test.ps1

# 성능 테스트
./scripts/performance-test.ps1
```

## 모니터링

### 주요 메트릭

- 이벤트 처리량 (events/sec)
- 평균 처리 지연시간 (ms)
- 감지된 이상 패턴 수
- Incident 발생 현황

### Kibana 대시보드

Kibana를 통해 상세한 로그 분석 및 시각화 가능

## 문서

- [API 문서](API_DOCUMENTATION.md)
- [배포 가이드](DEPLOYMENT_GUIDE.md)
- [운영 가이드](OPERATIONS_GUIDE.md)
- [성능 최적화](PERFORMANCE_OPTIMIZATION_GUIDE.md)

## 라이선스

MIT License

## Contact

임채령 (Chaeryeong Lim)
- Email: sa990422@gmail.com
- GitHub: [@Limchaereong](https://github.com/Limchaereong)
