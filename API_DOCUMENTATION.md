# PulseWatch API 문서

## 목차
1. [개요](#개요)
2. [인증](#인증)
3. [Incident API](#incident-api)
4. [Dashboard API](#dashboard-api)
5. [Metrics API](#metrics-api)
6. [Health Check API](#health-check-api)
7. [WebSocket API](#websocket-api)
8. [에러 코드](#에러-코드)

## 개요

### Base URL
```
http://localhost:8082/api
```

### 응답 형식
모든 API는 JSON 형식으로 응답합니다.

```json
{
  "data": {},
  "timestamp": "2026-02-07T10:00:00Z",
  "status": "success"
}
```

### 에러 응답
```json
{
  "error": "Error message",
  "timestamp": "2026-02-07T10:00:00Z",
  "status": "error",
  "code": "ERROR_CODE"
}
```

## 인증

현재 버전은 인증이 필요하지 않습니다. 향후 버전에서 JWT 기반 인증이 추가될 예정입니다.

## Incident API

### 1. Incident 목록 조회

**Endpoint**: `GET /api/incidents`

**설명**: Incident 목록을 페이징하여 조회합니다.

**Query Parameters**:
| 파라미터 | 타입 | 필수 | 기본값 | 설명 |
|---------|------|------|--------|------|
| page | integer | No | 0 | 페이지 번호 (0부터 시작) |
| size | integer | No | 20 | 페이지 크기 (최대 100) |
| serviceId | string | No | - | 서비스 ID 필터 |
| status | string | No | - | 상태 필터 (OPEN, IN_PROGRESS, RESOLVED) |
| severity | string | No | - | 심각도 필터 (CRITICAL, HIGH, MEDIUM, LOW) |
| sort | string | No | detectedAt,desc | 정렬 기준 |

**Request Example**:
```bash
curl -X GET "http://localhost:8082/api/incidents?page=0&size=20&severity=CRITICAL&status=OPEN"
```

**Response Example**:
```json
{
  "content": [
    {
      "incidentId": "INC-20260207-001",
      "serviceId": "user-service",
      "apiName": "/api/users/{id}",
      "patternType": "ERROR_SPIKE",
      "severity": "CRITICAL",
      "status": "OPEN",
      "detectedAt": "2026-02-07T10:00:00Z",
      "description": "Error rate increased from 2% to 10%",
      "triggerMetrics": {
        "errorRate": 0.10,
        "avgLatency": 250,
        "throughput": 1000
      }
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20
  },
  "totalElements": 45,
  "totalPages": 3,
  "last": false
}
```

### 2. Incident 상세 조회

**Endpoint**: `GET /api/incidents/{id}`

**설명**: 특정 Incident의 상세 정보를 조회합니다.

**Path Parameters**:
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| id | string | Yes | Incident ID |

**Request Example**:
```bash
curl -X GET "http://localhost:8082/api/incidents/INC-20260207-001"
```

**Response Example**:
```json
{
  "incidentId": "INC-20260207-001",
  "serviceId": "user-service",
  "apiName": "/api/users/{id}",
  "patternType": "ERROR_SPIKE",
  "severity": "CRITICAL",
  "status": "OPEN",
  "detectedAt": "2026-02-07T10:00:00Z",
  "resolvedAt": null,
  "description": "Error rate increased from 2% to 10%",
  "triggerMetrics": {
    "errorRate": 0.10,
    "avgLatency": 250,
    "throughput": 1000,
    "p95Latency": 500,
    "p99Latency": 800
  },
  "timeline": [
    {
      "timestamp": "2026-02-07T10:00:00Z",
      "event": "DETECTED",
      "description": "Incident detected"
    },
    {
      "timestamp": "2026-02-07T10:01:00Z",
      "event": "ALERT_SENT",
      "description": "Slack alert sent"
    }
  ],
  "relatedIncidents": [
    "INC-20260207-002"
  ]
}
```

### 3. Incident 해결

**Endpoint**: `POST /api/incidents/{id}/resolve`

**설명**: Incident를 해결 상태로 변경합니다.

**Path Parameters**:
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| id | string | Yes | Incident ID |

**Request Body**:
```json
{
  "resolution": "Scaled up pods from 3 to 6. Error rate normalized."
}
```

**Request Example**:
```bash
curl -X POST "http://localhost:8082/api/incidents/INC-20260207-001/resolve" \
  -H "Content-Type: application/json" \
  -d '{"resolution": "Scaled up pods from 3 to 6"}'
```

**Response Example**:
```json
{
  "message": "Incident resolved successfully",
  "incidentId": "INC-20260207-001"
}
```

### 4. Incident 담당자 할당

**Endpoint**: `POST /api/incidents/{id}/assign`

**설명**: Incident에 담당자를 할당합니다.

**Path Parameters**:
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| id | string | Yes | Incident ID |

**Request Body**:
```json
{
  "assignedTo": "john.doe@example.com"
}
```

**Request Example**:
```bash
curl -X POST "http://localhost:8082/api/incidents/INC-20260207-001/assign" \
  -H "Content-Type: application/json" \
  -d '{"assignedTo": "john.doe@example.com"}'
```

**Response Example**:
```json
{
  "message": "Incident assigned successfully",
  "incidentId": "INC-20260207-001",
  "assignedTo": "john.doe@example.com"
}
```

## Dashboard API

### 1. Dashboard 개요 조회

**Endpoint**: `GET /api/dashboard/overview`

**설명**: Dashboard 개요 정보를 조회합니다.

**Request Example**:
```bash
curl -X GET "http://localhost:8082/api/dashboard/overview"
```

**Response Example**:
```json
{
  "openIncidents": 12,
  "criticalIncidents": 3,
  "highIncidents": 5,
  "mediumIncidents": 4,
  "incidentsBySeverity": {
    "CRITICAL": 3,
    "HIGH": 5,
    "MEDIUM": 4,
    "LOW": 0
  },
  "incidentsByService": {
    "user-service": 5,
    "order-service": 4,
    "payment-service": 3
  },
  "recentIncidents": [
    {
      "incidentId": "INC-20260207-001",
      "serviceId": "user-service",
      "severity": "CRITICAL",
      "detectedAt": "2026-02-07T10:00:00Z"
    }
  ]
}
```

### 2. 서비스 상태 조회

**Endpoint**: `GET /api/dashboard/services`

**설명**: 모든 서비스의 상태를 조회합니다.

**Request Example**:
```bash
curl -X GET "http://localhost:8082/api/dashboard/services"
```

**Response Example**:
```json
[
  {
    "serviceId": "user-service",
    "status": "DEGRADED",
    "openIncidents": 3,
    "criticalIncidents": 1,
    "avgLatency": 250,
    "errorRate": 0.05,
    "throughput": 1000
  },
  {
    "serviceId": "order-service",
    "status": "HEALTHY",
    "openIncidents": 0,
    "criticalIncidents": 0,
    "avgLatency": 150,
    "errorRate": 0.01,
    "throughput": 500
  }
]
```

## Metrics API

### 1. 시계열 데이터 조회

**Endpoint**: `GET /api/metrics/timeseries`

**설명**: 특정 서비스/API의 시계열 메트릭을 조회합니다.

**Query Parameters**:
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| serviceId | string | Yes | 서비스 ID |
| apiName | string | Yes | API 이름 |
| range | string | Yes | 시간 범위 (1h, 6h, 24h, 7d) |

**Request Example**:
```bash
curl -X GET "http://localhost:8082/api/metrics/timeseries?serviceId=user-service&apiName=/api/users/{id}&range=1h"
```

**Response Example**:
```json
{
  "serviceId": "user-service",
  "apiName": "/api/users/{id}",
  "range": "1h",
  "dataPoints": [
    {
      "timestamp": "2026-02-07T09:00:00Z",
      "avgLatency": 150,
      "p95Latency": 300,
      "p99Latency": 500,
      "errorRate": 0.02,
      "throughput": 1000
    },
    {
      "timestamp": "2026-02-07T09:05:00Z",
      "avgLatency": 180,
      "p95Latency": 350,
      "p99Latency": 600,
      "errorRate": 0.03,
      "throughput": 950
    }
  ]
}
```

### 2. 집계 데이터 조회

**Endpoint**: `GET /api/metrics/aggregation`

**설명**: 특정 서비스의 집계 메트릭을 조회합니다.

**Query Parameters**:
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| serviceId | string | Yes | 서비스 ID |
| metric | string | Yes | 메트릭 타입 (latency, errorRate, throughput) |
| range | string | Yes | 시간 범위 (1h, 6h, 24h, 7d) |

**Request Example**:
```bash
curl -X GET "http://localhost:8082/api/metrics/aggregation?serviceId=user-service&metric=latency&range=24h"
```

**Response Example**:
```json
{
  "serviceId": "user-service",
  "metric": "latency",
  "range": "24h",
  "aggregation": {
    "avg": 180,
    "min": 50,
    "max": 800,
    "p50": 150,
    "p95": 400,
    "p99": 650
  }
}
```

## Health Check API

### 1. 전체 Health Check

**Endpoint**: `GET /health`

**설명**: 전체 시스템의 Health 상태를 조회합니다.

**Request Example**:
```bash
curl -X GET "http://localhost:8082/health"
```

**Response Example**:
```json
{
  "status": "UP",
  "timestamp": "2026-02-07T10:00:00Z",
  "components": {
    "kafka": "UP",
    "redis": "UP",
    "elasticsearch": "UP"
  }
}
```

### 2. Kafka Health Check

**Endpoint**: `GET /health/kafka`

**Request Example**:
```bash
curl -X GET "http://localhost:8082/health/kafka"
```

**Response Example**:
```json
{
  "status": "UP",
  "details": {
    "brokers": 3,
    "topics": 3
  }
}
```

### 3. Redis Health Check

**Endpoint**: `GET /health/redis`

**Request Example**:
```bash
curl -X GET "http://localhost:8082/health/redis"
```

**Response Example**:
```json
{
  "status": "UP",
  "details": {
    "version": "7.0.0",
    "usedMemory": "2.5GB",
    "maxMemory": "4GB"
  }
}
```

### 4. Elasticsearch Health Check

**Endpoint**: `GET /health/elasticsearch`

**Request Example**:
```bash
curl -X GET "http://localhost:8082/health/elasticsearch"
```

**Response Example**:
```json
{
  "status": "UP",
  "details": {
    "clusterName": "pulse-cluster",
    "clusterStatus": "green",
    "nodes": 3,
    "indices": 15
  }
}
```

## WebSocket API

### 연결

**Endpoint**: `ws://localhost:8082/ws`

**Protocol**: STOMP over WebSocket

### 구독 토픽

#### 1. Incident 업데이트
```javascript
// 연결
const socket = new SockJS('http://localhost:8082/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, () => {
  // Incident 토픽 구독
  stompClient.subscribe('/topic/incidents', (message) => {
    const notification = JSON.parse(message.body);
    console.log('Incident notification:', notification);
  });
});
```

**알림 타입**:
- `NEW_INCIDENT`: 새 Incident 발생
- `INCIDENT_RESOLVED`: Incident 해결
- `INCIDENT_ASSIGNED`: 담당자 할당

**알림 예시**:
```json
{
  "type": "NEW_INCIDENT",
  "timestamp": "2026-02-07T10:00:00Z",
  "data": {
    "incidentId": "INC-20260207-001",
    "serviceId": "user-service",
    "severity": "CRITICAL",
    "patternType": "ERROR_SPIKE"
  }
}
```

#### 2. Metrics 업데이트
```javascript
stompClient.subscribe('/topic/metrics', (message) => {
  const notification = JSON.parse(message.body);
  console.log('Metrics update:', notification);
});
```

**알림 예시**:
```json
{
  "type": "METRICS_UPDATE",
  "timestamp": "2026-02-07T10:00:00Z",
  "data": {
    "openIncidents": 12,
    "criticalIncidents": 3,
    "services": {
      "user-service": {
        "status": "DEGRADED",
        "errorRate": 0.05
      }
    }
  }
}
```

## 에러 코드

| 코드 | HTTP 상태 | 설명 |
|------|-----------|------|
| INCIDENT_NOT_FOUND | 404 | Incident를 찾을 수 없음 |
| INVALID_PARAMETER | 400 | 잘못된 파라미터 |
| INTERNAL_ERROR | 500 | 내부 서버 오류 |
| SERVICE_UNAVAILABLE | 503 | 서비스 일시적으로 사용 불가 |
| ELASTICSEARCH_ERROR | 500 | Elasticsearch 오류 |
| REDIS_ERROR | 500 | Redis 오류 |

**에러 응답 예시**:
```json
{
  "error": "Incident not found",
  "code": "INCIDENT_NOT_FOUND",
  "timestamp": "2026-02-07T10:00:00Z",
  "path": "/api/incidents/INC-INVALID"
}
```

## Rate Limiting

현재 버전은 Rate Limiting이 적용되지 않습니다. 향후 버전에서 추가될 예정입니다.

## Pagination

모든 목록 조회 API는 페이징을 지원합니다.

**Request**:
```
GET /api/incidents?page=0&size=20
```

**Response**:
```json
{
  "content": [...],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "offset": 0
  },
  "totalElements": 100,
  "totalPages": 5,
  "last": false,
  "first": true,
  "numberOfElements": 20
}
```

## 추가 리소스

- [Swagger UI](http://localhost:8082/swagger-ui.html) - 대화형 API 문서
- [Postman Collection](./postman/PulseWatch.postman_collection.json) - API 테스트 컬렉션
- [운영 가이드](./OPERATIONS_GUIDE.md) - 시스템 운영 가이드

## 지원

문의사항이 있으시면 sa990422@gmail.com으로 연락주세요.

