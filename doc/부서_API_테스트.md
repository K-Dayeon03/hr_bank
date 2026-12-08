# 부서(Department) API 테스트 가이드

> 부서 API를 **어떤 도구로, 어떤 순서로, 무엇을 확인하며** 테스트하는지 정리한 문서입니다.

## 목차

1. [테스트 환경](#1-테스트-환경)
2. [테스트 도구](#2-테스트-도구)
3. [API 목록](#3-api-목록)
4. [테스트 시나리오](#4-테스트-시나리오)
5. [자주 만난 문제와 해결](#5-자주-만난-문제와-해결)
6. [배운 점](#6-배운-점)

---

## 1. 테스트 환경

| 항목 | 내용 |
|---|---|
| 서버 주소 | `http://localhost:8080` |
| DB | H2 메모리 DB (`jdbc:h2:mem:hrbank`) |
| 인증 | 없음 (`SecurityConfig`에서 모든 요청 허용, CSRF 비활성화) |
| 에러 응답 | `GlobalExceptionHandler`가 `ErrorResponse` 형식으로 응답 |

> ⚠️ **H2 메모리 DB라서 서버를 재시작하면 데이터가 모두 사라집니다.**
> 재시작 후에는 등록(1번)부터 다시 시작하고, 첫 부서의 id는 다시 `1`이 됩니다.

---

## 2. 테스트 도구

### 2-1. IntelliJ HTTP Client

- 파일 위치: `http/department.http`
- 사용법
  1. 서버(`HrBankApplication`)를 먼저 실행합니다.
  2. `department.http`를 열고, 각 요청 옆의 초록색 ▶ 버튼을 **위에서부터 순서대로** 누릅니다.
  3. 아래 창에서 **상태 코드 → 응답 본문** 순서로 확인합니다.
- 장점: 요청 내용이 코드와 함께 Git에 남아서 팀원과 공유하기 쉽습니다.
- 주의: 파일에서 `###`는 **"새 요청의 시작"** 표시입니다. 일반 설명은 `#` 한 개로 적습니다.

### 2-2. Postman

- **데스크톱 앱** 또는 **Desktop Agent**를 사용합니다.
  - 웹 브라우저 Postman은 클라우드를 거쳐 요청을 보내기 때문에 `localhost`에 닿지 않습니다.
- 사용법
  1. `New → HTTP`로 새 요청을 만듭니다.
  2. 메서드(POST / GET / PATCH / DELETE)를 고르고 주소를 입력합니다.
  3. POST·PATCH는 `Body → raw → JSON`을 선택하고 JSON을 붙여 넣습니다.
  4. `Send`를 누르고 상태 코드와 응답을 확인합니다.
- 만든 요청은 `departments` 컬렉션에 저장해 둡니다.

---

## 3. API 목록

| 기능 | 메서드 | 주소 | 요청 본문 | 성공 응답 |
|---|---|---|---|---|
| 부서 등록 | `POST` | `/api/departments` | 이름, 설명, 설립일 | `201 Created` + 부서 정보 |
| 부서 상세 조회 | `GET` | `/api/departments/{id}` | 없음 | `200 OK` + 부서 정보 |
| 부서 수정 | `PATCH` | `/api/departments/{id}` | 이름, 설명, 설립일 | `200 OK` + 수정된 부서 정보 |
| 부서 삭제 | `DELETE` | `/api/departments/{id}` | 없음 | `204 No Content` (본문 없음) |

**요청 본문 예시**

```json
{
  "name": "개발팀",
  "description": "백엔드 개발 담당",
  "establishedDate": "2020-01-01"
}
```

**성공 응답 예시 (등록)**

```json
{
  "id": 1,
  "name": "개발팀",
  "description": "백엔드 개발 담당",
  "establishedDate": "2020-01-01",
  "employeeCount": 0
}
```

**에러 응답 형식**

```json
{
  "status": 400,
  "message": "이미 존재하는 부서 이름입니다.",
  "timestamp": "2026-12-08T19:50:00"
}
```

---

## 4. 테스트 시나리오

### 4-1. 정상 흐름 ✅

| 순서 | 요청 | 기대 결과 | 확인할 것 |
|---|---|---|---|
| 1 | 부서 등록 (`개발팀`) | `201` | 응답에 `id`가 생겼는지 |
| 2 | 상세 조회 (`id=1`) | `200` | 등록한 값이 그대로 나오는지 |
| 3 | 수정 (`플랫폼팀`으로 변경) | `200` | 이름·설명이 바뀌었는지 |
| 4 | 다시 상세 조회 | `200` | DB에 실제로 반영됐는지 |
| 5 | 삭제 (`id=1`) | `204` | 응답 본문이 비어 있는지 |
| 6 | 삭제 후 조회 | `400` | "존재하지 않는 부서입니다" 메시지 |

### 4-2. 일부러 실패시키기 ❌

| 테스트 | 보낸 값 | 기대 결과 | 막아 주는 곳 |
|---|---|---|---|
| 이름 중복 등록 | 같은 이름으로 두 번 등록 | `400` "이미 존재하는 부서 이름입니다." | `DepartmentService` → `existsByName` |
| 수정 시 이름 중복 | 다른 부서와 같은 이름으로 수정 | `400` "이미 존재하는 부서 이름입니다." | `DepartmentService` → `existsByNameAndIdNot` |
| 빈 이름 | `"name": ""` | `400` "name: 공백일 수 없습니다" | `@Valid` + `@NotBlank` |
| 설립일 누락 | `establishedDate` 없음 | `400` "establishedDate: 널이어서는 안됩니다" | `@Valid` + `@NotNull` |
| 없는 부서 조회 | `GET /api/departments/999` | `400` "존재하지 않는 부서입니다." | `getDepartmentOrThrow` |

> 💡 **실패 테스트가 진짜 공부입니다.** 성공보다 "내가 막으려고 한 걸 정말 막는지"를 확인하는 게 더 중요합니다.

---

## 5. 자주 만난 문제와 해결

| 증상 | 원인 | 해결 |
|---|---|---|
| `401 Unauthorized` | Spring Security가 기본으로 모든 요청을 막음 | `SecurityConfig`에서 `permitAll()` 설정 후 서버 재시작 |
| `403 Forbidden` (POST·PATCH·DELETE) | CSRF 보호 기능이 켜져 있음 | `SecurityConfig`에서 `csrf.disable()` |
| Postman `Cloud Agent Error: Cannot send requests to localhost` | 웹 Postman은 클라우드에서 요청을 보냄 | 데스크톱 앱 설치 또는 Desktop Agent 선택 |
| IntelliJ "병렬로 실행될 수 없습니다" | `.http` 파일에서 설명 줄을 `###`로 시작함 | 설명 줄은 `#` 한 개로 작성 |
| 중복 이름인데 `500 Internal Server Error` | 예외 처리기가 없어서 스프링이 500으로 응답 | `GlobalExceptionHandler`에서 `400`으로 변환 |
| 수정했는데 200인데도 값이 안 바뀜 | 컨트롤러 파라미터에 `@RequestBody` 누락 → 값이 모두 null | `@Valid @RequestBody` 추가 |

> 🔍 **에러가 나면 응답보다 IntelliJ 콘솔 로그를 먼저 봅니다.** 실제 원인 문장이 거기에 있습니다.

---

## 6. 배운 점

- 상태 코드는 "누가 잘못했는지"를 알려 준다.
  - `2xx` 성공 / `4xx` 요청한 쪽 잘못 / `5xx` 서버 잘못
- 예외 메시지를 꼭 적어야 `ErrorResponse`에서 원인을 보여 줄 수 있다.
- `localhost`는 "지금 이 컴퓨터"라는 뜻이라, 클라우드 도구에서는 닿지 않는다.

---

## TODO

- [ ] 없는 부서 조회를 `404 Not Found`로 분리 (`DepartmentNotFoundException`)
- [ ] 직원 도메인 생기면 "직원이 있는 부서는 삭제 불가" 테스트 추가
- [ ] 부서 목록 조회(검색·정렬·커서 페이지네이션) 테스트 추가
