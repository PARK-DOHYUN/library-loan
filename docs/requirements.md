# A구간 미니 프로젝트 — 도서 대출 관리 요구사항

Dec 5, 2026 · @박도현

## 1. 목표

로그인 없는 도서관 대출 API를 혼자 만들어, 이미 배운 CRUD·예외·페이징을 손에 익히고 처음으로 연관관계(책 1 : N 대출 기록)와 상태 규칙, @Query 통계를 다뤄 본다.

| 구분 | 내용 |
| --- | --- |
| 프로젝트 이름(예) | library-loan, 패키지 io.github.PARK\_DOHYUN.libraryloan |
| 복습할 것 | REST CRUD, DTO(record), 전역 예외 처리, @Valid, 페이징 + PageResponse, 메서드 이름 쿼리, PATCH, 엔티티 메서드로 상태 변경 |
| 새로 해 볼 것 | enum 필드 저장, 날짜 검증(필드 검증 vs 비즈니스 검증), @ManyToOne 연관관계, 상태에 따른 409, @Query + GROUP BY 통계, DTO로 바로 조회 |
| 하지 않는 것 | 회원/로그인(대출자는 이름 문자열로만 저장), 연체료 계산, 예약, 프론트 화면, 테스트 코드(선택) |
| 사용 기술 | Spring Boot 4, Java 21, Spring Data JPA, H2, Lombok, Validation, SpringDoc |

이 문서에 정해 두지 않은 부분(필드 길이, 메시지 문구 등)은 스스로 정하고, 정한 이유를 코드 리뷰 때 말할 수 있으면 된다.

## 2. 기능 목록

기능은 책 관리 6개, 대출 관리 6개, 통계 1개로 총 13개다. "새 개념" 열에 표시한 것이 이번 구간의 핵심 연습 포인트다.

| 번호 | 영역 | 기능 | 새 개념 |
| --- | --- | --- | --- |
| F1 | 책 | 책 등록 (ISBN 중복 불가) |  |
| F2 | 책 | 책 단건 조회 (현재 대출 가능 여부 포함) | exists 쿼리 |
| F3 | 책 | 책 목록 조회 + 제목/저자 조건 검색 + 페이징 | 조건 조합 |
| F4 | 책 | 책 정보 부분 수정 (제목, 저자만) |  |
| F5 | 책 | 책 삭제 (대출 기록이 있으면 불가) | 연관 데이터가 있을 때 삭제 |
| F6 | 책 | 특정 책의 대출 기록 조회 + 페이징 | 연관관계로 조회 |
| F7 | 대출 | 대출하기 (반납 예정일 지정) | @ManyToOne, enum, 날짜 검증, 409 |
| F8 | 대출 | 대출 단건 조회 (연체 여부 계산해서 응답) | 계산 필드 |
| F9 | 대출 | 대출 목록 조회 + 상태/대출자 이름 검색 + 페이징 | enum 파라미터 |
| F10 | 대출 | 연체 목록 조회 + 페이징 | 날짜 비교 쿼리 |
| F11 | 대출 | 반납하기 | 엔티티 메서드로 상태 변경 |
| F12 | 대출 | 대출 연장하기 (1회, +7일) | 여러 상태 규칙 |
| F13 | 통계 | 많이 빌린 책 TOP N | @Query, GROUP BY, DTO 조회 |

선택 도전(안 해도 A구간 완료로 인정): F13에 기간 필터(from, to) 추가, 서비스 테스트 코드 작성.

## 3. 데이터 (엔티티, 관계)

엔티티는 Book과 Loan 두 개이고, 책 1권에 대출 기록 여러 건이 붙는 1 : N 관계다. 연관관계는 Loan 쪽에만 @ManyToOne으로 두는 단방향이 기본이다.

### Book (책)

| 필드 | 타입 | 제약 | 설명 |
| --- | --- | --- | --- |
| id | Long | PK, 자동 생성 |  |
| title | String | 필수, 1\~100자 | 제목 |
| author | String | 필수, 1\~50자 | 저자 |
| isbn | String | 필수, 숫자 13자리, 유일(unique) | 등록 후 수정 불가 |
| createdAt | LocalDateTime | 자동 기록 | @CreationTimestamp |
| updatedAt | LocalDateTime | 자동 기록 | @UpdateTimestamp |

### Loan (대출 기록)

| 필드 | 타입 | 제약 | 설명 |
| --- | --- | --- | --- |
| id | Long | PK, 자동 생성 |  |
| book | Book | 필수, @ManyToOne(LAZY), FK book\_id | 어떤 책을 빌렸는지 |
| borrowerName | String | 필수, 1\~20자 | 대출자 이름 (회원 테이블 없음) |
| loanDate | LocalDate | 필수, 서버가 오늘 날짜로 설정 | 요청으로 받지 않음 |
| dueDate | LocalDate | 필수, 대출일 다음 날 \~ 14일 뒤 | 반납 예정일 |
| returnedDate | LocalDate | 반납 전에는 null | 실제 반납일 |
| status | LoanStatus | 필수, 문자열로 저장 | 대출 상태 |
| extended | boolean | 기본값 false | 연장했는지 |

### LoanStatus (enum)

| 값 | 뜻 |
| --- | --- |
| ON\_LOAN | 대출 중 |
| RETURNED | 반납 완료 |

- 연체(OVERDUE)는 enum 값으로 저장하지 않는다. 날짜가 지나면 저절로 바뀌는 상태라서, "status가 ON\_LOAN이고 dueDate가 오늘보다 이전"이면 연체로 계산한다.
- enum은 DB에 순서 번호가 아니라 이름 문자열로 저장한다. 왜 그래야 하는지는 직접 찾아보고 리뷰 때 설명해 보기.
- Book → Loan 방향의 @OneToMany(양방향)는 이번 구간에서 필수가 아니다. 단방향만으로 F6을 만들 수 있다.

## 4. API 표

API는 13개이고, 목록 조회는 모두 page/size/sort 파라미터와 PageResponse 형식을 쓴다. 기본 정렬은 id 내림차순(최신순), 기본 size는 10이다.

| 번호 | 메서드 | URL | 요청 | 성공 응답 |
| --- | --- | --- | --- | --- |
| F1 | POST | /api/books | body: title, author, isbn | 201 + BookResponse |
| F2 | GET | /api/books/{bookId} |  | 200 + BookDetailResponse (available 포함) |
| F3 | GET | /api/books | query: title?, author?, page, size, sort | 200 + PageResponse\<BookResponse> |
| F4 | PATCH | /api/books/{bookId} | body: title?, author? | 200 + BookResponse |
| F5 | DELETE | /api/books/{bookId} |  | 204 |
| F6 | GET | /api/books/{bookId}/loans | query: page, size | 200 + PageResponse\<LoanResponse> |
| F7 | POST | /api/loans | body: bookId, borrowerName, dueDate | 201 + LoanResponse |
| F8 | GET | /api/loans/{loanId} |  | 200 + LoanResponse |
| F9 | GET | /api/loans | query: status?, borrowerName?, page, size | 200 + PageResponse\<LoanResponse> |
| F10 | GET | /api/loans/overdue | query: page, size | 200 + PageResponse\<LoanResponse> |
| F11 | PATCH | /api/loans/{loanId}/return | 없음 | 200 + LoanResponse |
| F12 | PATCH | /api/loans/{loanId}/extend | 없음 | 200 + LoanResponse |
| F13 | GET | /api/stats/popular-books | query: limit (기본 5, 1\~20) | 200 + List\<PopularBookResponse> |

- 검색 조건: title과 author는 "포함" 검색(대소문자 무시), borrowerName은 정확히 일치. 값이 없거나 빈 문자열이면 그 조건은 빼고 검색한다.
- F3의 목록 응답(BookResponse)에는 available을 넣지 않는다. 넣으면 책 수만큼 쿼리가 더 나가는데, 이 문제(N+1)는 B구간에서 다룬다.

### 응답 모양

| DTO | 필드 |
| --- | --- |
| BookResponse | id, title, author, isbn, createdAt, updatedAt |
| BookDetailResponse | BookResponse의 필드 + available(지금 대출 가능한지) |
| LoanResponse | id, bookId, bookTitle, borrowerName, loanDate, dueDate, returnedDate, status, extended, overdue |
| PopularBookResponse | bookId, title, author, loanCount |

### 예시: F7 대출하기 (오늘이 2026-12-05라고 가정)

요청:

```json
{
  "bookId": 1,
  "borrowerName": "박도현",
  "dueDate": "2026-12-15"
}
```

응답 201:

```json
{
  "id": 7,
  "bookId": 1,
  "bookTitle": "자바의 정석",
  "borrowerName": "박도현",
  "loanDate": "2026-12-05",
  "dueDate": "2026-12-15",
  "returnedDate": null,
  "status": "ON_LOAN",
  "extended": false,
  "overdue": false
}
```

### 예시: F13 많이 빌린 책 (GET /api/stats/popular-books?limit=3)

```json
[
  { "bookId": 1, "title": "자바의 정석", "author": "남궁성", "loanCount": 5 },
  { "bookId": 4, "title": "토비의 스프링", "author": "이일민", "loanCount": 3 },
  { "bookId": 2, "title": "클린 코드", "author": "로버트 C. 마틴", "loanCount": 3 }
]
```

대출 횟수가 같을 때의 정렬 기준은 스스로 정한다(위 예시는 bookId 내림차순). 대출 기록이 0건인 책은 포함하지 않는다.

## 5. 규칙

규칙은 두 종류로 나눠서 구현한다. 값 하나만 보고 판단할 수 있으면 DTO의 검증 어노테이션(@Valid)으로, DB 조회나 다른 값과의 비교가 필요하면 서비스/엔티티에서 BusinessException으로 처리한다.

### 5-1. 입력 검증 (DTO + @Valid → 400 INVALID\_INPUT)

| 대상 | 규칙 |
| --- | --- |
| title | 공백 불가, 1\~100자 |
| author | 공백 불가, 1\~50자 |
| isbn | 공백 불가, 숫자 정확히 13자리 |
| PATCH /books 의 title, author | null이면 "안 바꿈", 값이 있으면 위 규칙과 같음 (빈 문자열은 400) |
| bookId | 필수, 1 이상 |
| borrowerName | 공백 불가, 1\~20자 |
| dueDate | 필수, 오늘보다 미래 (오늘 포함 안 됨) |
| limit (F13) | 1\~20, 없으면 5 |

### 5-2. 비즈니스 규칙 (서비스/엔티티 → BusinessException)

| 번호 | 규칙 | 위반 시 |
| --- | --- | --- |
| R1 | ISBN은 중복될 수 없다 | 409 DUPLICATE\_ISBN |
| R2 | 반납 예정일은 대출일로부터 14일 이내여야 한다 (예: 12-05 대출 → 12-19까지 가능) | 400 INVALID\_DUE\_DATE |
| R3 | 한 책은 동시에 한 건만 대출할 수 있다 (ON\_LOAN 기록이 있으면 대출 불가) | 409 BOOK\_ALREADY\_ON\_LOAN |
| R4 | 대출 기록이 한 건이라도 있는 책은 삭제할 수 없다 (기록 보존) | 409 BOOK\_HAS\_LOAN\_HISTORY |
| R5 | 이미 반납한 대출은 다시 반납하거나 연장할 수 없다 | 409 LOAN\_ALREADY\_RETURNED |
| R6 | 연장은 대출 1건당 1번만 가능하다 | 409 LOAN\_ALREADY\_EXTENDED |
| R7 | 연체 중인 대출은 연장할 수 없다 | 409 LOAN\_OVERDUE |
| R8 | 연장하면 dueDate가 현재 dueDate + 7일이 된다 (R2의 14일 제한은 연장에 적용하지 않음) |  |
| R9 | 반납하면 status는 RETURNED, returnedDate는 오늘이 된다 |  |

### 5-3. 대출 상태별로 할 수 있는 것

| 지금 상태 | 반납 (F11) | 연장 (F12) |
| --- | --- | --- |
| ON\_LOAN, 연체 아님, 연장 안 함 | 가능 → RETURNED | 가능 → extended = true |
| ON\_LOAN, 연체 아님, 이미 연장 | 가능 → RETURNED | 409 LOAN\_ALREADY\_EXTENDED |
| ON\_LOAN, 연체 중 | 가능 → RETURNED | 409 LOAN\_OVERDUE |
| RETURNED | 409 LOAN\_ALREADY\_RETURNED | 409 LOAN\_ALREADY\_RETURNED |

- 상태를 바꾸는 코드는 서비스가 아니라 Loan 엔티티 메서드(예: returnBook(), extend())에 둔다. 규칙 검사도 엔티티 안에서 할지 서비스에서 할지 스스로 정하고, 이유를 리뷰 때 말해 보기.
- 여러 규칙이 동시에 걸리면(예: 반납된 대출을 연장) 표의 위쪽 규칙 번호가 먼저다. 즉 R5가 R6, R7보다 먼저 검사된다.
- "오늘"은 서버 시간 기준 LocalDate.now()로 한다.

## 6. 에러 상황

ErrorCode는 아래 12개를 만든다. 모든 에러는 기존에 쓰던 ErrorResponse 형식으로 응답하고, 메시지 문구는 자유롭게 정한다.

| ErrorCode | HTTP | 발생 상황 | 관련 API |
| --- | --- | --- | --- |
| INVALID\_INPUT | 400 | @Valid 검증 실패 (어떤 필드가 왜 틀렸는지 응답에 포함) | F1, F4, F7, F13 |
| INVALID\_DUE\_DATE | 400 | 반납 예정일이 대출일로부터 14일을 넘음 (R2) | F7 |
| INVALID\_PARAMETER | 400 | 쿼리/경로 파라미터 타입이 틀림 (예: status=ABC, bookId=abc) | F2, F9 등 |
| INVALID\_REQUEST\_BODY | 400 | JSON 형식이 깨졌거나 날짜 형식이 틀림 (예: "dueDate": "12/15") | F1, F4, F7 |
| BOOK\_NOT\_FOUND | 404 | 없는 bookId로 조회/수정/삭제/대출 | F2, F4, F5, F6, F7 |
| LOAN\_NOT\_FOUND | 404 | 없는 loanId로 조회/반납/연장 | F8, F11, F12 |
| DUPLICATE\_ISBN | 409 | 이미 등록된 ISBN으로 등록 (R1) | F1 |
| BOOK\_ALREADY\_ON\_LOAN | 409 | 대출 중인 책을 또 대출 (R3) | F7 |
| BOOK\_HAS\_LOAN\_HISTORY | 409 | 대출 기록이 있는 책을 삭제 (R4) | F5 |
| LOAN\_ALREADY\_RETURNED | 409 | 반납된 대출을 반납/연장 (R5) | F11, F12 |
| LOAN\_ALREADY\_EXTENDED | 409 | 이미 연장한 대출을 또 연장 (R6) | F12 |
| LOAN\_OVERDUE | 409 | 연체 중인 대출을 연장 (R7) | F12 |

- INVALID\_PARAMETER와 INVALID\_REQUEST\_BODY는 Spring이 컨트롤러에 도달하기 전에 던지는 예외다. 어떤 예외 클래스인지 직접 일부러 틀린 요청을 보내 로그에서 찾고, GlobalExceptionHandler에 추가한다.
- dueDate가 오늘이거나 과거면 INVALID\_INPUT(5-1), 14일을 넘으면 INVALID\_DUE\_DATE(R2)다. 같은 필드인데 왜 다른 곳에서 검사하는지가 이번 구간의 핵심 질문 중 하나다.
- 없는 bookId로 대출하면 404 BOOK\_NOT\_FOUND다. 400이 아닌 이유도 생각해 보기.

## 7. 구현 순서

아는 것 → 새로운 것 순서로 7단계에 나눠 만든다. 한 단계가 Swagger에서 동작하는 것을 확인한 뒤 다음 단계로 넘어간다.

| 단계 | 할 일 | 대상 | 막혔을 때 떠올릴 키워드 |
| --- | --- | --- | --- |
| 1 | 프로젝트 생성, H2 콘솔, Swagger, 공통 예외 구조 가져오기 | 설정 | spring-boot-h2console |
| 2 | 책 CRUD (등록, 단건, 목록, 수정, 삭제) + ISBN 중복 | F1\~F5 (삭제 규칙 R4는 6단계 뒤) | existsBy, unique |
| 3 | 책 목록 조건 검색 | F3 | Containing, IgnoreCase |
| 4 | Loan 엔티티 + enum + 대출하기 | F7, R2, R3 | @ManyToOne, @Enumerated, @Future |
| 5 | 대출 조회 (단건, 목록, 연체, 책별 기록) | F6, F8, F9, F10, F2의 available | findByBookId, Before |
| 6 | 반납, 연장, 책 삭제 규칙 | F11, F12, R4\~R9 | 엔티티 메서드, 변경 감지 |
| 7 | 많이 빌린 책 통계 | F13 | @Query, GROUP BY, select new |

힌트가 필요하면 "몇 단계 / 무엇을 하려는데 / 어떤 에러나 결과가 나왔는지"를 같이 알려 주면 코드 없이 개념과 방향만 알려 준다.

## 8. 완료 기준

아래 항목을 모두 체크하면 코드 리뷰를 요청한다. 리뷰 때는 엔티티, 서비스, 리포지토리, 컨트롤러, ErrorCode, GlobalExceptionHandler 코드를 보여 주면 된다.

### 기능

- [ ] F1\~F13이 Swagger에서 모두 성공 응답을 돌려준다
- [ ] 에러 상황 표의 12개 ErrorCode를 각각 일부러 발생시켜 확인했다 (어떤 요청으로 확인했는지 메모)
- [ ] 책 3권을 각각 다른 횟수로 대출·반납한 뒤 F13 순위가 맞는다
- [x] H2 콘솔에서 loan 테이블의 book\_id(FK)와 status 값이 문자열로 저장된 것을 확인했다
- [ ] 연체 데이터를 만드는 방법을 스스로 찾아 F10과 R7을 확인했다 (dueDate는 미래만 받으므로 API만으로는 못 만든다)

### 코드

- [x] 엔티티에 @Setter가 없고, 상태 변경은 엔티티 메서드로만 한다
- [x] 컨트롤러는 엔티티를 직접 반환하지 않고 DTO(record)만 반환한다
- [x] @ManyToOne에 fetch = LAZY를 지정했다
- [ ] 조회 서비스와 변경 서비스의 @Transactional 설정을 구분했다
- [ ] 새로 쓴 코드에 "무엇을 + 왜" 주석을 달았다

### 설명할 수 있어야 하는 것 (리뷰 때 질문함)

- [ ] 연체를 enum에 넣지 않고 계산한 이유
- [ ] dueDate 검사를 두 곳으로 나눈 이유
- [ ] 연관관계의 주인(FK를 가진 쪽)이 Loan인 이유
- [ ] 반납 처리 때 save()를 호출하지 않아도 DB가 바뀌는 이유 (또는 호출했다면 왜 호출했는지)
- [ ] 같은 책에 대출 요청 2개가 동시에 들어오면 R3가 지켜지는지 (답을 몰라도 됨, 생각만 해 보기)
