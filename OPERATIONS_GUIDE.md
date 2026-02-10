# PulseWatch 운영 가이드

## 목차
1. [시스템 시작](#시스템-시작)
2. [시스템 중지](#시스템-중지)
3. [모니터링](#모니터링)
4. [백업 및 복구](#백업-및-복구)
5. [트러블슈팅](#트러블슈팅)
6. [유지보수](#유지보수)

## 시스템 시작

### 1. 인프라 시작
```powershell
# Docker 인프라 시작 (Kafka, Redis, Elasticsearch)
.\scripts\start-infrastructure.ps1

# 상태 확인
.\scripts\check-system-status.ps1
```

### 2. Kafka Topic 생성
```powershell
# Topic 생성 (최초 1회만)
.\scripts\create-topics.ps1
```

### 3. 애플리케이션 시작

#### pulse-core (Stream Processor)
```powershell
cd pulse-core
mvn spring-boot:run
```
- **Port**: 8080
- **역할**: 이벤트 처리 및 패턴 감지

#### pulse-alert (Alert Channel)
```powershell
cd pulse-alert
mvn spring-boot:run
```
- **Port**: 8081
- **역할**: 알림 전송 및 자동 대응

#### pulse-api (Backend API)
```powershell
cd pulse-api
mvn spring-boot:run
```
- **Port**: 8082
- **역할**: REST API 및 WebSocket

#### pulse-dashboard (Frontend)
```powershell
cd pulse-dashboard
npm install  # 최초 1회만
npm start
```
- **Port**: 3000
- **역할**: 웹 대시보드

### 4. 시작 순서
1. **인프라** (Kafka, Redis, Elasticsearch)
2. **pulse-core** (이벤트 처리)
3. **pulse-alert** (알림)
4. **pulse-api** (API)
5. **pulse-dashboard** (UI)

## 시스템 중지

### 1. 애플리케이션 중지
```powershell
# 각 애플리케이션 터미널에서 Ctrl+C
```

### 2. 인프라 중지
```powershell
.\scripts\stop-infrastructure.ps1
```

### 3. 완전 정리 (데이터 삭제)
```powershell
cd docker
docker-compose down -v  # 볼륨까지 삭제
```

## 모니터링

### 1. 인프라 모니터링

#### Kafka
```powershell
# Kafka UI 접속
http://localhost:8080

# Consumer Lag 확인
docker exec pulse-kafka-1 kafka-consumer-groups `
  --bootstrap-server localhost:9092 `
  --group pulse-stream-processor `
  --describe
```

#### Redis
```powershell
# Redis CLI 접속
docker exec -it pulse-redis redis-cli

# 메모리 사용량
INFO memory

# 키 개수
DBSIZE

# 특정 패턴 키 조회
KEYS window:*
```

#### Elasticsearch
```powershell
# Cluster Health
curl http://localhost:9200/_cluster/health?pretty

# Index 목록
curl http://localhost:9200/_cat/indices?v

# Kibana 접속
http://localhost:5601
```

### 2. 애플리케이션 모니터링

#### Health Check
```powershell
# pulse-core
curl http://localhost:8080/actuator/health

# pulse-alert
curl http://localhost:8081/actuator/health

# pulse-api
curl http://localhost:8082/health
```

#### Metrics
```powershell
# JVM 메트릭
curl http://localhost:8082/actuator/metrics

# 특정 메트릭
curl http://localhost:8082/actuator/metrics/jvm.memory.used
```

### 3. 로그 확인

#### 애플리케이션 로그
```powershell
# pulse-core 로그
tail -f pulse-core/logs/application.log

# pulse-api 로그
tail -f pulse-api/logs/application.log
```

#### Docker 로그
```powershell
# Kafka 로그
docker logs pulse-kafka-1 -f

# Elasticsearch 로그
docker logs pulse-elasticsearch-1 -f
```

## 백업 및 복구

### 1. Elasticsearch 백업

#### 스냅샷 저장소 설정
```bash
curl -X PUT "localhost:9200/_snapshot/pulse_backup" -H 'Content-Type: application/json' -d'
{
  "type": "fs",
  "settings": {
    "location": "/usr/share/elasticsearch/backup"
  }
}'
```

#### 스냅샷 생성
```bash
curl -X PUT "localhost:9200/_snapshot/pulse_backup/snapshot_$(date +%Y%m%d)" -H 'Content-Type: application/json' -d'
{
  "indices": "pulse-incidents-*,pulse-metrics-*",
  "ignore_unavailable": true,
  "include_global_state": false
}'
```

#### 스냅샷 복구
```bash
curl -X POST "localhost:9200/_snapshot/pulse_backup/snapshot_20260207/_restore"
```

### 2. Redis 백업

#### RDB 백업
```powershell
# 즉시 백업
docker exec pulse-redis redis-cli SAVE

# 백업 파일 복사
docker cp pulse-redis:/data/dump.rdb ./backup/redis-backup-$(Get-Date -Format 'yyyyMMdd').rdb
```

#### 복구
```powershell
# Redis 중지
docker stop pulse-redis

# 백업 파일 복사
docker cp ./backup/redis-backup-20260207.rdb pulse-redis:/data/dump.rdb

# Redis 시작
docker start pulse-redis
```

### 3. Kafka 백업

#### Topic 데이터 백업
```powershell
# Consumer로 데이터 읽어서 파일로 저장
docker exec pulse-kafka-1 kafka-console-consumer `
  --bootstrap-server localhost:9092 `
  --topic pulse-log-events `
  --from-beginning `
  --max-messages 10000 > backup/kafka-backup-$(Get-Date -Format 'yyyyMMdd').json
```

## 트러블슈팅

### 1. Kafka 문제

#### Consumer Lag 증가
**증상**: Consumer가 Producer를 따라가지 못함

**해결**:
```powershell
# 1. Consumer 상태 확인
docker exec pulse-kafka-1 kafka-consumer-groups `
  --bootstrap-server localhost:9092 `
  --group pulse-stream-processor `
  --describe

# 2. pulse-core 인스턴스 추가 (스케일 아웃)
# 3. max-poll-records 조정
```

#### Topic 생성 실패
**증상**: Topic이 생성되지 않음

**해결**:
```powershell
# Kafka 로그 확인
docker logs pulse-kafka-1

# Zookeeper 상태 확인
docker exec pulse-zookeeper zkServer.sh status

# Topic 수동 생성
docker exec pulse-kafka-1 kafka-topics `
  --create `
  --bootstrap-server localhost:9092 `
  --topic pulse-log-events `
  --partitions 12 `
  --replication-factor 3
```

### 2. Redis 문제

#### 메모리 부족
**증상**: Redis가 새 키를 저장하지 못함

**해결**:
```powershell
# 1. 메모리 사용량 확인
docker exec pulse-redis redis-cli INFO memory

# 2. Eviction Policy 확인
docker exec pulse-redis redis-cli CONFIG GET maxmemory-policy

# 3. 불필요한 키 삭제
docker exec pulse-redis redis-cli FLUSHDB

# 4. maxmemory 증가
docker exec pulse-redis redis-cli CONFIG SET maxmemory 8gb
```

#### 연결 실패
**증상**: 애플리케이션이 Redis에 연결하지 못함

**해결**:
```powershell
# 1. Redis 상태 확인
docker exec pulse-redis redis-cli PING

# 2. 포트 확인
netstat -an | findstr 6379

# 3. Redis 재시작
docker restart pulse-redis
```

### 3. Elasticsearch 문제

#### Cluster Yellow/Red
**증상**: Cluster 상태가 Green이 아님

**해결**:
```powershell
# 1. Cluster 상태 확인
curl http://localhost:9200/_cluster/health?pretty

# 2. Unassigned Shards 확인
curl http://localhost:9200/_cat/shards?v

# 3. Shard 재할당
curl -X POST "localhost:9200/_cluster/reroute?retry_failed=true"

# 4. Replica 수 조정
curl -X PUT "localhost:9200/pulse-incidents-*/_settings" -H 'Content-Type: application/json' -d'
{
  "index": {
    "number_of_replicas": 0
  }
}'
```

#### 인덱싱 느림
**증상**: 데이터 저장이 느림

**해결**:
```powershell
# 1. Refresh Interval 증가
curl -X PUT "localhost:9200/pulse-incidents-*/_settings" -H 'Content-Type: application/json' -d'
{
  "index": {
    "refresh_interval": "30s"
  }
}'

# 2. Bulk 크기 증가
# application.yml에서 bulk-size 조정
```

### 4. 애플리케이션 문제

#### OutOfMemoryError
**증상**: JVM Heap 메모리 부족

**해결**:
```powershell
# JVM 옵션 추가
export JAVA_OPTS="-Xms2g -Xmx4g -XX:+UseG1GC"
mvn spring-boot:run
```

#### 느린 응답 시간
**증상**: API 응답이 느림

**해결**:
```powershell
# 1. 캐시 확인
curl http://localhost:8082/actuator/metrics/cache.gets

# 2. 데이터베이스 쿼리 최적화
# 3. Connection Pool 크기 증가
```

## 유지보수

### 1. 정기 작업

#### 일일 작업
- [ ] 시스템 Health Check
- [ ] 로그 확인
- [ ] Consumer Lag 확인
- [ ] 디스크 사용량 확인

#### 주간 작업
- [ ] Elasticsearch 스냅샷 생성
- [ ] Redis RDB 백업
- [ ] 로그 파일 정리
- [ ] 성능 메트릭 리뷰

#### 월간 작업
- [ ] 전체 시스템 백업
- [ ] 보안 패치 적용
- [ ] 성능 테스트 실행
- [ ] 용량 계획 검토

### 2. 로그 관리

#### 로그 로테이션
```xml
<!-- logback-spring.xml -->
<rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
    <fileNamePattern>logs/application-%d{yyyy-MM-dd}.log</fileNamePattern>
    <maxHistory>30</maxHistory>
    <totalSizeCap>10GB</totalSizeCap>
</rollingPolicy>
```

#### 로그 정리
```powershell
# 30일 이상 된 로그 삭제
Get-ChildItem -Path ".\logs" -Filter "*.log" | 
  Where-Object { $_.LastWriteTime -lt (Get-Date).AddDays(-30) } | 
  Remove-Item
```

### 3. 데이터 정리

#### Elasticsearch 인덱스 삭제
```bash
# 90일 이상 된 인덱스 삭제
curl -X DELETE "localhost:9200/pulse-incidents-2023-*"
```

#### Redis 키 정리
```bash
# TTL이 만료된 키 정리 (자동)
# 수동 정리가 필요한 경우
redis-cli --scan --pattern "window:*" | xargs redis-cli DEL
```

## 지원 및 문의

문의사항이 있으시면 sa990422@gmail.com으로 연락주세요.

## 추가 문서

- [설치 가이드](./docker-setup-guide.md)
- [성능 최적화 가이드](./PERFORMANCE_OPTIMIZATION_GUIDE.md)
- [API 문서](./API_DOCUMENTATION.md)
- [아키텍처 문서](./.kiro/specs/pulse-watch-core/complete-architecture.md)
