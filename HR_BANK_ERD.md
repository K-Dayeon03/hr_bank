# HR Bank ERD

IntelliJ Markdown Preview에서 Mermaid 플러그인을 통해 확인할 수 있는 HR Bank ERD입니다.

1) 스웨거 API와 요구사항 명세서 보고 초기 작성 내용
![HR Bank ERD](/Users/apple/Desktop/codeit-13th-develop/hr_bank/HR Bank_ERD.png)

2) 상세 ERD develop 필요 -> codex 이용 후 아래와 같이 개선

```mermaid
erDiagram
    DEPARTMENTS ||--o{ EMPLOYEES : "has"
    FILES ||--o{ EMPLOYEES : "used as profile image"
    FILES ||--o{ BACKUPS : "stores backup file"

    DEPARTMENTS {
        BIGINT id PK "NOT NULL"
        VARCHAR name "NOT NULL, UNIQUE"
        VARCHAR description "NULL"
        DATE establishedDate "NULL"
        DATETIME createdAt "NOT NULL"
        DATETIME updatedAt "NOT NULL"
    }

    EMPLOYEES {
        BIGINT id PK "NOT NULL"
        VARCHAR name "NOT NULL"
        VARCHAR email "NOT NULL, UNIQUE"
        VARCHAR employeeNumber UK "NOT NULL, UNIQUE"
        BIGINT departmentId FK "NOT NULL, references departments.id"
        VARCHAR position "NOT NULL"
        DATE hireDate "NOT NULL"
        VARCHAR status "NOT NULL"
        BIGINT profileImageId FK "NULL, references files.id"
        DATETIME createdAt "NOT NULL"
        DATETIME updatedAt "NOT NULL"
    }

    FILES {
        BIGINT id PK "NOT NULL"
        VARCHAR originalName "NOT NULL"
        VARCHAR storedName "NOT NULL, UNIQUE"
        VARCHAR contentType "NOT NULL"
        BIGINT size "NOT NULL"
        VARCHAR path "NOT NULL"
        DATETIME createdAt "NOT NULL"
    }

    CHANGE_LOGS {
        BIGINT id PK "NOT NULL"
        VARCHAR type "NOT NULL"
        VARCHAR employeeNumber "NOT NULL, employees.employeeNumber value"
        TEXT details "NOT NULL"
        VARCHAR memo "NULL"
        VARCHAR ipAddress "NULL"
        DATETIME createdAt "NOT NULL"
    }

    BACKUPS {
        BIGINT id PK "NOT NULL"
        VARCHAR worker "NOT NULL"
        DATETIME startedAt "NOT NULL"
        DATETIME endedAt "NULL"
        VARCHAR status "NOT NULL, IN_PROGRESS|COMPLETED|FAILED|SKIPPED"
        BIGINT fileId FK "NULL, references files.id"
        TEXT message "NULL"
        DATETIME createdAt "NOT NULL"
    }
```

## 테이블 정리

| 테이블 | 설명 |
| --- | --- |
| `departments` | 부서 정보 |
| `employees` | 직원 정보 |
| `files` | 프로필 이미지, 백업 파일 등 업로드 파일 메타데이터 |
| `change_logs` | 직원 정보 변경 이력 |
| `backups` | 백업 실행 이력 |

## 제약 조건

| 구분 | 컬럼 | 제약 |
| --- | --- | --- |
| PK | `departments.id` | 부서 기본키 |
| PK | `employees.id` | 직원 기본키 |
| PK | `files.id` | 파일 기본키 |
| PK | `change_logs.id` | 변경 이력 기본키 |
| PK | `backups.id` | 백업 이력 기본키 |
| FK | `employees.departmentId` | `departments.id` 참조, `NOT NULL` |
| FK | `employees.profileImageId` | `files.id` 참조, `NULL` 허용 |
| FK | `backups.fileId` | `files.id` 참조, `NULL` 허용 |
| UNIQUE | `departments.name` | 부서명 중복 방지 |
| UNIQUE | `employees.email` | 이메일 중복 방지 |
| UNIQUE | `employees.employeeNumber` | 사원번호 중복 방지, PK가 아닌 일반 컬럼 |
| UNIQUE | `files.storedName` | 저장 파일명 중복 방지 |

## NULL 허용 여부

| 테이블 | NULL 허용 컬럼 | 이유 |
| --- | --- | --- |
| `departments` | `description`, `establishedDate` | 부가 정보이므로 선택 입력 가능 |
| `employees` | `profileImageId` | 프로필 이미지는 선택 등록 가능 |
| `change_logs` | `memo`, `ipAddress` | 변경 사유와 요청 IP는 상황에 따라 없을 수 있음 |
| `backups` | `endedAt`, `fileId`, `message` | 진행 중이거나 SKIPPED/FAILED 상태에서는 파일이 없을 수 있음 |

## 관계 설명

| 관계 | 설명 |
| --- | --- |
| `departments.id` -> `employees.departmentId` | 하나의 부서는 여러 직원을 가질 수 있습니다. 직원은 반드시 하나의 부서에 속합니다. |
| `files.id` -> `employees.profileImageId` | 하나의 파일은 직원 프로필 이미지로 사용될 수 있습니다. 직원의 프로필 이미지는 선택 사항입니다. |
| `files.id` -> `backups.fileId` | 백업 결과 파일이 생성된 경우 해당 파일을 참조합니다. `SKIPPED` 또는 실패 상태에서는 `fileId`가 `NULL`일 수 있습니다. |
| `employees.employeeNumber` -> `change_logs.employeeNumber` | 변경 이력은 사원번호 값을 저장합니다. 이력 보존을 위해 FK 제약은 두지 않고 값으로만 연결합니다. |

## 상태 값 예시

### `employees.status`

| 값 | 의미 |
| --- | --- |
| `ACTIVE` | 재직 |
| `ON_LEAVE` | 휴직 |
| `RESIGNED` | 퇴사 |

### `backups.status`

| 값 | 의미 |
| --- | --- |
| `IN_PROGRESS` | 백업 진행 중 |
| `COMPLETED` | 백업 완료 |
| `FAILED` | 백업 실패 |
| `SKIPPED` | 백업 생략 |
