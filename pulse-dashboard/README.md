# PulseWatch Dashboard

React 기반 실시간 Incident Detection Dashboard

## 시작하기

### 필수 요구사항
- Node.js 16 이상
- npm 또는 yarn

### 설치

```bash
# 의존성 설치
npm install

# 개발 서버 시작
npm start
```

개발 서버는 [http://localhost:3000](http://localhost:3000)에서 실행됩니다.

### 환경 변수

`.env` 파일에서 다음 환경 변수를 설정할 수 있습니다:

```
REACT_APP_API_URL=http://localhost:8082/api
REACT_APP_WS_URL=http://localhost:8082/ws
```

## 주요 기능

### 1. Dashboard Overview
- 실시간 Incident 통계
- Severity별 분류
- 서비스별 분류
- WebSocket을 통한 자동 업데이트

### 2. Incident List
- 페이징 지원
- 실시간 Incident 알림
- 브라우저 알림 지원
- 상태별 필터링

### 3. 실시간 통신
- WebSocket (STOMP) 연결
- 자동 재연결
- Heartbeat 지원

## 기술 스택

- React 18 - UI 프레임워크
- TypeScript - 타입 안정성
- Redux Toolkit - 상태 관리
- Material-UI - UI 컴포넌트
- Axios - HTTP 클라이언트
- STOMP.js - WebSocket 통신
- React Router - 라우팅

## 프로젝트 구조

```
src/
├── components/          # React 컴포넌트
│   ├── Dashboard/      # Dashboard 관련 컴포넌트
│   └── Incidents/      # Incident 관련 컴포넌트
├── hooks/              # Custom Hooks
├── services/           # API 서비스
├── store/              # Redux Store
├── types/              # TypeScript 타입 정의
├── App.tsx             # 메인 App 컴포넌트
└── index.tsx           # 엔트리 포인트
```

## 사용 가능한 스크립트

### npm start
개발 모드로 앱을 실행합니다.

### npm test
테스트 러너를 실행합니다.

### npm run build
프로덕션용 빌드를 생성합니다.

## API 연동

Backend API (pulse-api)와 연동하여 다음 기능을 제공합니다:

- GET /api/incidents - Incident 목록 조회
- GET /api/incidents/{id} - Incident 상세 조회
- GET /api/dashboard/overview - Dashboard 개요
- POST /api/incidents/{id}/resolve - Incident 해결
- POST /api/incidents/{id}/assign - 담당자 할당

## WebSocket 연결

다음 토픽을 구독하여 실시간 업데이트를 받습니다:

- /topic/incidents - Incident 알림
- /topic/dashboard - Dashboard 업데이트
- /topic/heartbeat - 연결 상태 확인

## 브라우저 알림

새로운 Incident 발생 시 브라우저 알림을 표시합니다.
알림 권한을 허용해야 합니다.

## 커스터마이징

Material-UI 테마는 App.tsx에서 수정할 수 있습니다.

## 라이선스

MIT License
