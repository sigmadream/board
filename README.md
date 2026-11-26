# 게시판 통합 서비스 (Board)

> 사용자 게시판(`web-board`)과 관리자 서비스(`web-board-admin`)를 하나의 스프링 부트(Spring Boot) 4.0 애플리케이션으로 통합한 프로젝트입니다.

## 프로젝트 구조

```text
board/
├── build.gradle
├── settings.gradle
└── src/
    ├── main/
    │   ├── java/com/sangkon/
    │   │   ├── BoardApplication.java      # 단일 통합 진입점
    │   │   ├── config/                    # 통합 보안, JPA, 타임리프, 웹소켓, Data REST 설정
    │   │   ├── bbs/                       # 사용자 게시판
    │   │   └── admin/                     # 관리자 기능
    │   └── resources/
    │       ├── application.yaml           # 프로파일별 DB 및 애플리케이션 설정
    │       ├── db/migration/              # Flyway 스키마(V1) 및 시드 데이터(V2)
    │       ├── static/                    # 정적 리소스 (CSS, JS, 이미지)
    │       └── templates/                 # 게시판 및 관리자 타임리프 템플릿
    └── test/                              # 단위, 슬라이스, 통합 테스트
```

## 데이터베이스 프로파일 구성

기본 실행 시 별도의 외부 데이터베이스 설치 없이 내장 H2 데이터베이스로 바로 기동되며, Flyway가 스키마 생성(`V1__init.sql`)과 초기 데이터 적재(`V2__seed_data.sql`)를 자동으로 수행합니다.

- 기본 프로파일 (`default`): H2 인메모리 데이터베이스 (`jdbc:h2:mem:boarddb;DB_CLOSE_DELAY=-1`)
- 로컬 파일 프로파일 (`local`): H2 파일 데이터베이스 (`jdbc:h2:file:./.data/boarddb;AUTO_SERVER=TRUE`), 재시작 후에도 데이터 유지
- 운영 프로파일 (`postgres`): PostgreSQL 연동 (`POSTGRES_URL`, `POSTGRES_USER`, `POSTGRES_PASSWORD` 환경 변수 지원)
- 테스트 프로파일 (`test`): 테스트 전용 H2 인메모리 데이터베이스

## 실행 및 테스트 방법

1. 전체 테스트를 실행합니다.

```powershell
.\gradlew.bat clean test
```

2. 기본 H2 인메모리 데이터베이스로 애플리케이션을 실행합니다.

```powershell
.\gradlew.bat bootRun
```

3. H2 파일 데이터베이스(`local` 프로파일)로 실행하려면 아래 명령어를 사용합니다.

```powershell
.\gradlew.bat bootRun --args='--spring.profiles.active=local'
```

## 주요 경로 안내

- 사용자 게시판
  - `/` 또는 `/articles`: 게시글 목록 및 검색 (비로그인 접근 가능)
  - `/articles/search-hashtag`: 해시태그별 게시글 검색
  - `/articles/{articleId}`: 게시글 상세 및 댓글/대댓글
  - `/articles/form`: 게시글 작성 및 수정 (입력값 검증 적용)
- 관리자 페이지
  - `/admin`: 관리자 대시보드 (`/management/articles` 포워딩)
  - `/management/articles`, `/management/articles/page`: 게시글 관리 및 서버 사이드 페이징 JSON API
  - `/management/article-comments`, `/management/article-comments/page`: 댓글 관리 및 서버 사이드 페이징 JSON API
  - `/management/user-accounts`, `/management/user-accounts/page`: 회원 관리 및 서버 사이드 페이징 JSON API
  - `/admin/members`, `/api/admin/members`: 어드민 계정 관리
  - `/chat`: STOMP 웹소켓(WebSocket) 채팅 엔드포인트

## 기본 테스트 계정

초기 Flyway 시드 데이터(`V2__seed_data.sql`)에 아래 테스트 계정이 포함되어 있습니다.

- 관리자 계정
  - `sd1` / `qwer1234` (`ADMIN`)
  - `sd2` / `qwer1234` (`MANAGER`)
  - `sd3` / `qwer1234` (`MANAGER`, `DEVELOPER`)
- 일반 사용자 계정
  - `sd4` / `qwer1234` (`USER`)

## 환경 변수 (선택 사항)

카카오 OAuth2 로그인을 실제로 사용하려면 아래 환경 변수를 설정해 주세요.

- `KAKAO_OAUTH_CLIENT_ID`: 카카오 REST API 클라이언트 ID
- `KAKAO_OAUTH_CLIENT_SECRET`: 카카오 클라이언트 시크릿
