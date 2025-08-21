# Internship Assignment

간단한 **JWT 인증/인가**와 **역할(Role) 기반 접근 제어**를 제공하는 Spring Boot 애플리케이션입니다.  
데이터베이스 없이 **인메모리 저장소**로 동작하며, Swagger UI로 API 문서가 제공됩니다.

---

## 🔗 바로가기

- **Swagger UI**: `http://52.78.13.34/docs`  
  
- **배포된 API Base URL**: `http://52.78.13.34` (기본 포트 **8080**, 보안그룹/프록시로 외부 80 → 내부 8080 프록시)

---

## 📌 프로젝트 개요

### JWT 기반 인증·인가 API
- Spring Security + JWT로 로그인/토큰재발급/권한검사를 제공
- 사용자 회원가입/로그인, JWT 발급/검증
- `USER` / `ADMIN` 권한 분리 및 관리자 전용 API 보호
- **인메모리 저장** (DB 미사용)
- Swagger(OpenAPI) 기반 API 문서
- 관리 편의를 위해 관리자 시드(bootstrap) 기능 제공
- 모든 API별 성공/실패 테스트 케이스 => 테스트 코드 실행
- AWS EC2 배포 (systemd + Nginx 리버스 프록시)

---

## 🛠 기술 스택

- **Java 17**, **Spring Boot 3.5.x**, Spring Web, Spring Security  
- **JWT (jjwt 0.12.x)**  
- **springdoc-openapi** (Swagger UI)  
- **Gradle**  
- 배포: **AWS EC2 (Ubuntu)**, **systemd**, **Nginx**

---

## 🚀 실행 방법

### <로컬 실행>

#### (1) 사전 준비
- JDK 17+, Gradle

#### (2) 환경변수 설정 (예시)
> 운영/배포에서는 안전한 값으로 변경하세요.

**PowerShell (Windows)**
```powershell
$env:JWT_SECRET_KEY = "paste-256bit-or-longer-secret"
$env:APP_BOOTSTRAP_ADMIN_ENABLED = "true"
$env:APP_ADMIN_USERNAME = "admin"
$env:APP_ADMIN_PASSWORD = "Admin123!"
$env:APP_ADMIN_NICKNAME = "관리자"
$env:SPRING_PROFILES_ACTIVE = "prod"
$env:SERVER_PORT = "8080"
```

#### (3) 빌드 & 실행
```bash
./gradlew clean bootJar
java -jar build/libs/*SNAPSHOT.jar
# 또는
./gradlew bootRun
```
- 기본 바인딩: 0.0.0.0:8080
- Swagger UI: http://localhost:8080/docs

---

## 📚 API 명세

### <인증/인가 흐름>

#### 🔐POST /auth/login : 로그인 → Authorization 헤더에 Bearer <액세스 토큰> 발급, Refresh-Token 헤더에 리프레시 토큰 발급
#### 🔐POST /token/refresh : Refresh-Token 헤더로 액세스 토큰 재발급(응답 헤더 Authorization)
- 회원가입 → 로그인 → JWT 발급(Access Token) → Authorization: Bearer <token> 로 보호 API 접근
- 토큰 만료/불일치 시 표준 에러 응답(JSON) 반환

### <권한>

#### 🔐/admin/ : ROLE_ADMIN 필요
#### 🔐그 외 엔드포인트 : 인증 필요
#### 🔐문서/정적 리소스( /docs, /swagger-ui/**, /v3/api-docs/** ) : PermitAll

### 엔드포인트

| Method | Path                         | 권한  | 설명                                         |
|:-----:|------------------------------|:----:|----------------------------------------------|
| `POST`  | `/signup`                     | ALL  | 회원가입                                      |
| `POST`  | `/auth/login`                 | ALL  | 로그인(JWT 발급)                              |
| `POST`  | `/token/refresh`              | ALL  | 리프레시 토큰으로 Access 재발급<br/>(구성 시) |
| `PATCH` | `/admin/users/{userId}/roles` | ADMIN| 사용자 권한 변경(예: ADMIN 부여)              |

> 실제 컨트롤러 네이밍/경로는 프로젝트 소스의 `AuthController`, `AdminController` 기준입니다.

## 🚀 배포 / 엔드포인트
> 배포 환경: AWS EC2 (Ubuntu 24.04 LTS), Nginx 리버스 프록시(80 → 8080), systemd 서비스
- 베이스 URL : http://52.78.13.34
- Swagger UI : http://52.78.13.34/docs
- 나머지 엔드포인트는 Swagger에서 직접 테스트 가능
> 브라우저에서 404가 보이면 /docs 로 접속하거나, Nginx 기본 페이지가 캐시된 경우 새로고침/강력 새로고침(CTRL+F5)을 시도하세요.

## 📌 설계 및 구현 포인트
### <JWT 인증/인가 전용 필터 2단 구성>
#### =>`JwtAuthenticationFilter` : /auth/login 로그인 처리, 토큰 발급
#### =>`JwtAuthorizationFilter` : 모든 요청의 Authorization: Bearer 검증
- 액세스 만료 + 유효한 리프레시 토큰 존재 시 자동 재발급(헤더 세팅)

### <전역 예외 처리 @RestControllerAdvice>
- 표준화된 에러 바디(code, message)로 응답

### <관리자 자동 시드(환경 변수 기반)>
- APP_BOOTSTRAP_ADMIN_ENABLED=true 면 서버 기동 시 관리자 계정 생성

### <포트/어뎁터로 인메모리 Repository분리>
- `domain`은 비즈니스 규칙과 **포트(인터페이스)** 만 의존
- `adapter-in` 은 Web MVC(Controller), Security Filter
- `adapter-out` 은 **In-Memory Repository**(현재) → RDB/JPA(향후)로 교체 가능
- 의존성 방향: `adapter → application/domain` (반대 아님)

## 🔍 트러블슈팅
### <Swagger 500/NoSuchMethodError>
- springdoc-openapi 버전 호환성 이슈. Spring Boot 3.5.x 에 맞춰 springdoc 2.x 사용 및 @RestControllerAdvice 스캔 범위 조정으로 해결.
### <JWT WeakKeyException>
- HS256 이상 규격에 맞는 256bit+ 시크릿 필요. openssl rand -base64 48 등으로 생성.
### <포트 충돌(8080 in use)>
- 이전 프로세스 종료 후 systemd로 단일 인스턴스 관리. Nginx를 80에서 8080으로 프록시.
