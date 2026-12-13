
# 회고: A구간 미니 프로젝트 1 — 도서 대출 관리

이 프로젝트에서 한 실수를 주제별로 모았다. 항목마다 **무엇을 했나 → 왜 문제인가 → 어떻게 바꿨나 → 기억할 원칙** 순서로 적었다.
다음 프로젝트에서 같은 실수가 다시 나오는지 비교하는 기준으로 쓴다.

---

## 1. 계층의 역할 (가장 많이 헤맨 부분)

### 1-1. DTO가 DB를 조회하려고 했다

**무엇을 했나**
대출 요청 DTO에서 Book을 찾으려고 Repository, Service를 차례로 넘겨받았다. 그다음에는 컨트롤러가 Book을 받도록 했다.

```java
// DTO에 Repository를 넘김
public Loan Loaned(BookRepository repository) {
    Book book = repository.getReferenceById(bookId);
    ...
}

// 컨트롤러가 Book을 받음
public ResponseEntity<LoanResponse> create(LoanRequest request, Book book) { ... }
```

**왜 문제인가**
- 계층마다 맡은 일이 정해져 있다. DB 조회와 규칙 검사는 **서비스**의 일이다.
- DTO나 컨트롤러가 DB를 조회하면 "없으면 404" 같은 규칙이 여러 곳에 흩어져서, 어디서 무엇을 검사하는지 찾기 어려워진다.
- HTTP 요청으로 Book 엔티티가 만들어질 방법은 없다. 클라이언트가 아는 건 `bookId` 숫자뿐이다.

**어떻게 바꿨나**

```java
// DTO: 받은 Book으로 조립만 한다 (DB 접근 없음)
public Loan toEntity(Book book) {
    return Loan.builder().book(book).borrowerName(borrowerName).dueDate(dueDate).build();
}

// 서비스: 찾기(404) → 규칙 검사 → 저장
Book book = bookRepository.findById(request.bookId())
        .orElseThrow(() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND));
Loan saved = loanRepository.save(request.toEntity(book));
```

**기억할 원칙**

| 계층 | 하는 일 | DB 접근 |
| --- | --- | --- |
| Controller | 요청 받기, 응답 보내기 | ✗ |
| Service | 찾기, 규칙 검사, 저장 | ✓ |
| DTO | 값 담기, 입력 검증, 조립 | ✗ |

### 1-2. DTO에 엔티티 타입 필드를 두었다

**무엇을 했나** `LoanRequest`에 `Book book` 필드를 두었다.

**왜 문제인가** 클라이언트는 JSON으로 책 전체를 보낼 수 없고, 보낸다 해도 그건 DB에서 꺼낸 진짜 엔티티가 아니다. JPA는 DB에 없는 객체를 참조한 채 저장할 수 없다.

**어떻게 바꿨나** `Long bookId`를 받고, 서비스에서 `findById`로 진짜 엔티티를 찾았다.

**기억할 원칙** 연관관계가 있어도 **요청 DTO는 id만** 받는다.

### 1-3. `getReferenceById`로 존재 확인을 대신하려 했다

**왜 문제인가**

| 메서드 | DB 조회 | 없는 id일 때 |
| --- | --- | --- |
| `findById` | 바로 SELECT | Optional이 비어 있음 → `orElseThrow`로 404 |
| `getReferenceById` | 하지 않음 (껍데기 프록시만 만듦) | 나중에 접근하거나 저장할 때 예외 → 500 |

요구사항이 "없으면 404"라서 `findById`가 맞다. `getReferenceById`는 존재가 확실할 때 SELECT를 아끼는 용도다.

---

## 2. 트랜잭션

### 2-1. 변경 메서드에 `@Transactional`을 빠뜨렸다

**무엇을 했나** 클래스에 `@Transactional(readOnly = true)`를 걸어 두고, 대출하기, 반납, 연장에 `@Transactional`을 따로 붙이지 않았다. (여러 번 반복된 실수)

**왜 문제인가**
`readOnly = true`인 트랜잭션에서는 Hibernate가 변경 내용을 DB에 반영(flush)하지 않는다. 그래서 반납 API가 응답으로는 RETURNED를 돌려주지만, **다시 조회하면 ON_LOAN 그대로**다. 응답만 보면 버그를 놓친다.

**어떻게 바꿨나** 값을 바꾸는 서비스 메서드마다 `@Transactional`을 붙였다.

**기억할 원칙**
- 클래스: `readOnly = true` (조회가 기본)
- 생성, 수정, 삭제, 상태 변경 메서드: `@Transactional` 따로
- 확인할 때는 **변경 API 호출 → 단건 조회 다시 하기**까지 한다.

### 2-2. 다른 패키지의 `@Transactional`을 import했다

**무엇을 했나** `jakarta.transaction.Transactional`을 import해서 `readOnly`에 빨간 줄이 떴다.

**왜 문제인가** 같은 이름의 어노테이션이 두 개 있다. Jakarta(JTA) 것에는 `readOnly` 속성이 없다.

**기억할 원칙** Spring 기능을 쓸 때는 `org.springframework...`로 시작하는 import를 고른다.

---

## 3. JPA 매핑

### 3-1. 연관관계 필드에 `@Column`을 붙였다

```java
@ManyToOne(fetch = FetchType.LAZY)
@Column(nullable = false)   // ✗ 앱 시작 에러
private Book book;
```

**왜 문제인가** `@Column`은 일반 값 컬럼용이다. 연관관계는 FK 컬럼을 만들기 때문에 FK 전용 어노테이션을 써야 하고, Hibernate는 시작할 때 이걸 검사해서 에러를 낸다.

**어떻게 바꿨나** `@JoinColumn(nullable = false)`. name을 생략하면 `book_id`가 기본이지만, 명시하면 코드만 봐도 FK 이름이 보인다.

**기억할 원칙** Java에서는 `Book book`(객체), DB에는 `BOOK_ID`(숫자) 하나로 저장된다. H2에서 직접 확인했다.

### 3-2. `@CreatedDate`를 설정 없이 썼다

**왜 문제인가** Spring Data의 Auditing 기능이라, 설정을 켜야(`@EnableJpaAuditing`, `@EntityListeners`) 값이 들어간다. 설정이 없으니 loanDate가 null → NOT NULL 위반.

**어떻게 바꿨나** 요구사항이 "서버가 오늘 날짜로 설정"이라서, 생성자에서 `LocalDate.now()`를 직접 넣었다.

**기억할 원칙** 어노테이션을 붙였는데 값이 안 들어가면, 그 어노테이션이 **추가 설정이 필요한 기능**인지 확인한다.

### 3-3. enum 저장 방식을 지정하지 않았다

**왜 문제인가** 기본값은 ORDINAL(순서 번호 0, 1)이다. 나중에 enum 중간에 값을 추가하거나 순서를 바꾸면, DB에 이미 저장된 숫자의 의미가 바뀐다.

**어떻게 바꿨나** `@Enumerated(EnumType.STRING)` → DB에 `ON_LOAN` 문자열로 저장.

### 3-4. 계산해야 할 값을 필드로 저장했다

**무엇을 했나** `boolean overdue` 필드와 `Overdue()` 메서드를 만들었다. 아무도 호출하지 않아서 항상 false였다.

**왜 문제인가** 연체는 날짜가 지나면 **저절로** 바뀌는 상태다. 저장하면 누군가 매일 갱신해 줘야 하고, 안 하면 틀린 값이 남는다.

**어떻게 바꿨나**

```java
// 연체 = 대출 중이고 기한이 오늘보다 이전. 저장하지 않고 필요할 때 계산한다
public boolean isOverdue() {
    return status == LoanStatus.ON_LOAN && dueDate.isBefore(LocalDate.now());
}
```

**기억할 원칙** 다른 값으로 **계산할 수 있는 값은 저장하지 않는다.**

### 3-5. 메서드 이름 쿼리 키워드를 잘못 골랐다

| 실수 | 왜 문제인가 | 맞는 것 |
| --- | --- | --- |
| `findAllByStatusContaining` | `Containing`은 문자열 LIKE 검색용. enum에는 못 씀 | `findAllByStatus` |
| `...AndAuthor` (책 검색) | `=` 비교라서 "포함" 검색이 아님 | `...AndAuthorContainingIgnoreCase` |
| `...AndAuthorAndAuthor` | 조건이 3개가 되어 파라미터 수와 안 맞음 → 시작 에러 | 조건 하나는 한 번만 |
| 대출자 이름에 `Containing` | 요구사항은 "정확히 일치" | `findAllByBorrowerName` |

**기억할 원칙** 메서드 이름 조각은 그대로 SQL이 된다. `Containing` → `like '%?%'`, 없으면 `= ?`.

---

## 4. 조건과 비교 (방향이 자주 뒤집혔다)

### 4-1. 날짜 비교 방향이 반대였다

| 위치 | 실수 | 결과 |
| --- | --- | --- |
| `isOverdue()` | `dueDate.isAfter(오늘)` | 기한이 남은 대출을 연체로 표시 |
| R2 (14일 이내) | `isBefore(오늘+14)`면 예외 | 정상 대출은 막고 긴 대출은 통과 |
| R2 수정 1차 | `!isBefore(오늘+14)`면 예외 | 14일째(경계값)도 막힘 |

**왜 `!isBefore`가 틀렸나** "앞이 아니다"는 "**같거나** 뒤"다. 같은 날짜가 포함된다.

| 표현 | 뜻 | 정확히 14일째 |
| --- | --- | --- |
| `isAfter(d)` | 뒤 | false (통과) |
| `!isBefore(d)` | 같거나 뒤 | true (예외) |

**기억할 원칙**
- `!`로 뒤집지 말고, 원하는 뜻을 그대로 말하는 메서드를 쓴다.
- 비교 조건을 만들면 **평범한 값, 경계값, 경계 + 1** 세 개로 확인한다. (예: 6일, 14일, 15일)

### 4-2. boolean을 반대로 썼다

**무엇을 했나** `available = existsByBookIdAndStatus(id, ON_LOAN)`

**왜 문제인가** exists는 "대출 중인 기록이 **있다**"이고, available은 "대출 **가능**"이다. 정반대 의미다.

**어떻게 바꿨나** `available = !exists...`

**기억할 원칙** 변수 이름과 값의 의미가 같은지 한 문장으로 읽어 본다. "대출 중이 있으면 → 대출 가능?"처럼 읽히면 틀린 것이다.

### 4-3. 검색 조건 두 개를 `||` 하나로 분기했다

```java
// ✗ 한쪽만 비어도 findAll → 제목만 보내면 전체 목록이 나옴
Page<Book> books = (title이 비었음 || author가 비었음) ? findAll() : 검색();
```

**왜 문제인가** 조건 두 개면 경우가 4가지(둘 다, 제목만, 저자만, 없음)인데, 삼항 연산자 하나는 갈림길이 2개뿐이다.

**어떻게 바꿨나** 기능에 따라 두 가지 방법을 썼다.

| | 책 검색 (방법 B) | 대출 검색 (방법 A) |
| --- | --- | --- |
| 비교 방식 | 포함 (`like`) | 정확히 일치 (`=`), enum |
| 방법 | 빈 조건을 `""`로 바꾸고 메서드 하나 호출 | `if / else if` 4갈래, 메서드 4개 |
| 왜 되나 / 왜 이 방법인가 | `like '%%'`는 모든 문자열과 맞음 → 조건이 없는 것과 같음 | `= ''`은 아무것도 안 맞고, `status is null`도 0건 → `""` 방법을 못 씀 |

**기억할 원칙** "빈 값을 `""`로 바꾸는 방법"은 **LIKE 검색에서만** 통한다.

### 4-4. 서버가 정할 값을 클라이언트에게 받았다

**무엇을 했나** 연체 목록 API가 `status`, `dueDate`를 요청 파라미터로 받았다. 안 보내면 null → `status is null and due_date < null` → 항상 0건.

**왜 문제인가** "연체"는 규칙이 이미 정해진 개념(ON_LOAN + 기한 지남)이다. 클라이언트가 바꿀 수 있는 값이 아니다.

**어떻게 바꿨나** 서비스 안에서 `ON_LOAN`, `LocalDate.now()`를 직접 넣었다.

**기억할 원칙** 파라미터를 만들기 전에 "이 값을 **클라이언트가 정하는 게 맞나?**"를 먼저 묻는다.

---

## 5. 입력 검증

### 5-1. 검증 어노테이션을 타입이나 상황에 맞지 않게 썼다

| 실수 | 왜 문제인가 | 맞는 것 |
| --- | --- | --- |
| `Book`, `Long`, `LocalDate`에 `@NotBlank` | 문자열 전용이라 검증할 때 예외 → 500 | `@NotNull` (+ 숫자는 `@Positive`, 날짜는 `@Future`) |
| isbn에 `@Size(min=13, max=13)` | 영문 13자도 통과 | `@Pattern(regexp = "^\\d{13}$")` |
| PATCH DTO에 `@NotBlank` | 안 보낸 필드(null)도 400 → "보낸 것만 수정"이 안 됨 | null은 허용, 빈 값만 막기: `@Pattern(regexp = ".*\\S.*")` |
| `@Future` → `@FutureOrPresent`로 변경 | 요구사항은 "오늘 포함 안 됨" | `@Future`. 요구사항을 바꾸려면 문서부터 고친다 |

**기억할 원칙**
- `@Size`, `@Pattern`, `@Positive` 등은 **null이면 검사하지 않고 통과**시킨다. 필수 값이면 `@NotNull`/`@NotBlank`를 같이 쓴다.
- 이 성질을 거꾸로 이용하면 PATCH처럼 "없으면 그대로, 있으면 검사"를 만들 수 있다.

### 5-2. 정규식의 역슬래시를 4개 썼다

**무엇을 했나** `".*\\\\S.*"`

**왜 문제인가** Java 문자열에서 `\\`는 역슬래시 1개다. 4개를 쓰면 정규식은 `\\S`가 되고, 이는 "역슬래시 문자 + S"를 찾는다. 그래서 정상 제목도 항상 400.

**기억할 원칙** 정규식 `\d`, `\S`를 Java 문자열로 쓸 때는 `\\d`, `\\S` (역슬래시 **2개**).

### 5-3. `@RequestParam`의 기본값이 "필수"라는 걸 몰랐다

**무엇을 했나** 목록 조회와 통계에서 `@RequestParam`만 붙였다.

**왜 문제인가** 파라미터를 안 보내면 예외가 나고, 핸들러에 없는 예외라 안전망이 잡아 500이 된다.

**어떻게 바꿨나** 선택 값은 `required = false`, 기본값이 있으면 `defaultValue = "5"` (기본값이 있으면 자동으로 필수가 아니게 된다).

### 5-4. 입력 검증을 서비스에서 `IllegalArgumentException`으로 또 했다

**왜 문제인가**
- 컨트롤러의 `@Max(20)`이 이미 막아서 중복이다.
- `IllegalArgumentException`은 핸들러에 없어서 **500 + "서버 오류"**로 나간다. 사용자 실수인데 서버 잘못처럼 보인다.

**기억할 원칙**

| 규칙 종류 | 검사 위치 | 예외 |
| --- | --- | --- |
| 값 하나만 보고 판단 (필수, 길이, 범위, 형식, 미래 날짜) | DTO, 파라미터 어노테이션 | 자동 (`@Valid` 등) |
| 다른 값이나 DB와 비교 (14일 이내, 중복, 상태) | 서비스 | `BusinessException(ErrorCode)` |

서비스에서 직접 예외를 던질 때는 항상 `BusinessException` + `ErrorCode`.

---

## 6. 컨트롤러 매핑

| 실수 | 증상 | 이유 | 고친 것 |
| --- | --- | --- | --- |
| 수정에 `@PostMapping` | PATCH로 보내면 405 | 요구사항은 PATCH | `@PatchMapping` |
| `@DeleteMapping("/id")` | 삭제가 405 | 중괄호가 없으면 경로 변수가 아니라 글자 "id" | `"/{id}"` |
| 반납, 연장 둘 다 `@PatchMapping("/{id}")` | **앱 시작 실패** (Ambiguous mapping) | 같은 주소+메서드가 두 개면 Spring이 고를 수 없음 | `/{id}/return`, `/{id}/extend` |
| 책별 대출 기록을 `"/{id}"`로 | 책 단건 조회와 주소가 겹침 | 같은 이유 | `/{bookId}/loans` |
| 대출하기를 `POST /api/loans/{id}` + 본문 bookId | 책 번호를 두 곳에서 받음, 하나는 무시됨 | 대출 기록은 책의 하위 자원이 아님 | `POST /api/loans` + 본문 |
| `@RequestBody`, `@PathVariable`, `@GetMapping` 누락 | 값이 null, API가 아예 없음 | 어노테이션이 없으면 그냥 Java 메서드 | 모두 붙임 |
| `@GetMapping{"/{id}"}` | 컴파일 에러 | 어노테이션 값은 소괄호 | `@GetMapping("...")` |
| 주소 안 값을 `@RequestParam`으로 | 값이 안 들어옴 | `/books/1`의 1은 경로 변수 | `@PathVariable` |

**기억할 원칙**
- `/api/books/1` → `@PathVariable`, `/api/books?title=x` → `@RequestParam`, JSON 본문 → `@RequestBody`
- 새 API를 만들면 **기존 API 주소와 겹치는지** 확인한다.
- 고정 경로(`/overdue`)와 변수 경로(`/{id}`)가 같이 있으면 Spring은 고정 경로를 먼저 고른다.

### 6-1. List를 `PageResponse`로 감싸려 했다

**왜 문제인가** `PageResponse.from()`은 `Page`를 받는다. TOP N은 "다음 페이지"가 없는 목록이라 페이지 정보가 필요 없다.

**기억할 원칙** 반환 타입은 **Repository가 무엇을 돌려주는지**부터 확인한다. `Page` → `map` + `PageResponse`, 이미 DTO인 `List` → 그대로.

---

## 7. 예외 처리

### 7-1. 핸들러의 파라미터 타입이 어노테이션과 달랐다

```java
@ExceptionHandler(HandlerMethodValidationException.class)
public ResponseEntity<ErrorResponse> handle(MethodValidationException e)   // ✗ 다른 클래스
```

**왜 문제인가** Spring이 던져진 예외를 `e`에 넣지 못해 핸들러 실행이 실패한다. 그러면 Spring이 **자기 기본 형식**으로 400을 보낸다. 상태 코드는 맞아 보여서 놓치기 쉽다.

**기억할 원칙** 에러를 확인할 때는 **상태 코드뿐 아니라 응답 본문의 `code`**까지 본다. 우리 형식(`code`, `message`, `errors`)이 아니면 핸들러가 동작하지 않은 것이다.

### 7-2. 블록을 복사하고 일부만 고쳤다

**무엇을 했나** R5 블록을 복사해 R6을 만들고, 조건만 바꾸고 에러 코드는 `LOAN_ALREADY_RETURNED` 그대로 두었다. → 연장만 했는데 "이미 반납된 대출입니다"가 나옴.

**기억할 원칙** 복사한 뒤에는 **조건, 에러 코드, 주석 세 곳**을 다 바꿨는지 확인한다.

### 7-3. 에러 메시지를 "사용자가 한 행동"으로 썼다

| 처음 | 고친 것 |
| --- | --- |
| 대출 기록이 있는 도서를 삭제했습니다 | 대출 기록이 있는 도서는 삭제할 수 없습니다 |
| 반납된 대출을 연장하였습니다 | 이미 반납된 대출입니다 |

**왜 문제인가** 실패했는데 성공한 것처럼 읽히고, 한 코드를 여러 API(반납, 연장)에서 쓰면 일부 API에서는 틀린 문장이 된다.

**기억할 원칙** 메시지에는 **왜 안 되는지(규칙)**를 쓴다. 이 코드를 쓰는 모든 API에서 맞는 문장인지 확인한다.

### 7-4. 만들어 둔 ErrorCode를 핸들러에 연결하지 않았다

깨진 JSON(C005), 타입 불일치(C004)를 ErrorCode에 만들어 놓고 핸들러에서는 C001을 쓰고 있었다. **만든 것과 쓰는 곳이 연결됐는지**까지 확인해야 끝이다.

---

## 8. 엔티티 상태 변경 메서드

### 8-1. PATCH에서 null로 덮어썼다

```java
public void update(String title, String author) {
    this.title = title;     // ✗ author만 보내면 title이 null이 됨
    this.author = author;
}
```

**왜 문제인가** PATCH는 "보낸 것만 바꾸고 안 보낸 것은 그대로"라는 약속이다. 안 보낸 필드는 null로 들어오는데, 그대로 대입하면 기존 값이 지워지고 NOT NULL 위반으로 500.

**어떻게 바꿨나** null이 아닐 때만 대입. 빈 문자열은 DTO의 `@Pattern`이 먼저 막으므로 엔티티에서는 null만 보면 된다.

### 8-2. 반납할 때 엉뚱한 필드를 바꿨다

**무엇을 했나** `this.dueDate = LocalDate.now();` (반납 예정일을 덮어씀)

**왜 문제인가** 반납 예정일(약속)과 실제 반납일(사실)은 다른 정보다. 덮어쓰면 "기한보다 늦게 반납했는지" 기록이 사라진다.

**어떻게 바꿨나** `this.returnedDate = LocalDate.now();`

**기억할 원칙** 상태를 바꾸는 메서드를 만들면, 요구사항의 규칙(R9)과 **필드 이름을 한 줄씩** 대조한다.

---

## 9. Java 기본기

| 실수 | 왜 문제인가 | 맞는 것 |
| --- | --- | --- |
| 메서드 이름 `Returned()`, `Extend()` | 대문자 시작은 클래스 이름 관례 | 소문자 동사 `returnLoan()`, `extend()` |
| 메서드 이름 `return` | Java 예약어라 컴파일 에러 | `returnBook`, `returnLoan` |
| 필드 이름 `Id` | 필드는 소문자 시작 | `id` |
| 상세 조회 메서드 이름 `available` | boolean을 돌려줄 것처럼 읽힘 | `findById` |
| `Boolean isOverdue()` | null이 될 수 없는 값에 객체 타입 | `boolean` |
| `status.equals(LoanStatus.ON_LOAN)` | status가 null이면 NPE, 엉뚱한 타입과 비교해도 컴파일됨 | `status == LoanStatus.ON_LOAN` |
| `cond ? true : false` | 조건 자체가 이미 boolean | `return cond;` |
| `if (x) a = b;` (중괄호 없음) | 줄을 추가하면 `if` 밖으로 빠지는 버그가 생기기 쉬움 | 한 줄이라도 `{ }` |
| `Pageable pageable = ...` (파라미터와 같은 이름) | 이미 정의된 변수라 컴파일 에러 | 새로 만들 필요가 없으면 블록 삭제 |
| `List`에 `.map()` | `map`은 `Page`(또는 Stream)에만 있음 | 변환이 필요 없으면 그대로 반환 |
| `SELETE`, `SELLTE` | 오타 | 실행해서 에러 메시지로 바로 확인 |

### 9-1. 빨간 줄에서 "Create"를 골랐다

**무엇을 했나** `PageRequest`에 빨간 줄이 뜨자 `Alt + Enter`에서 **Create record 'PageRequest'**를 골라 빈 record가 생겼다. 그래서 `PageRequest.of(...)`가 계속 없다고 나왔다.

**왜 문제인가** `PageRequest`는 Spring Data에 이미 있는 클래스다. 직접 만든 빈 record에는 `of()`가 없다.

**기억할 원칙**
- Spring이나 Java에 원래 있는 이름(`Pageable`, `PageRequest`, `Sort`, `List`) → **Import**
- 내가 만들어야 하는 이름(`PageResponse` 같은 프로젝트 클래스) → Create 또는 다른 프로젝트에서 가져오기
- import 줄이 `org.springframework...`면 Spring 것, `io.github.park_dohyun...`면 내가 만든 것

---

## 10. SQL / JPQL

| 실수 / 헷갈린 것 | 정리 |
| --- | --- |
| SQL에 `l.bookId` | SQL은 **DB 컬럼 이름**(`BOOK_ID`, 스네이크 케이스). JPQL은 **Java 필드 이름**(`l.book`, `b.title`) |
| SELECT에 `b.TITLE`, GROUP BY에는 없음 | 집계 함수(COUNT 등)가 아닌 컬럼은 **GROUP BY에도** 써야 한다. 묶음 안 여러 행 중 어느 값을 보여 줄지 DB가 정할 수 없기 때문 |
| SELECT에 COUNT만 | 어느 책의 숫자인지 알 수 없다. 묶는 기준도 SELECT에 넣는다 |
| 동점 정렬 기준 없음 | 같은 값일 때 순서가 매번 달라질 수 있다. `ORDER BY COUNT(l) DESC, b.id ASC` |
| JPQL에서 LIMIT | JPA 표준 JPQL에는 없다. Spring Data에서는 `PageRequest.of(0, limit)`을 넘겨 개수를 제한한다 (limit을 요청마다 바꿀 수 있다는 장점도 있다) |
| COUNT 결과 타입 | `Long`. DTO 필드를 `int`로 하면 실행할 때 에러 |
| `SELECT new ...Dto(...)` | 패키지 전체 이름, 그리고 **record 필드 순서와 타입**이 정확히 같아야 한다 |

**기억할 원칙** 새 쿼리는 **H2 콘솔에서 SQL로 먼저** 결과를 확인하고 JPQL로 옮긴다. 새 문법과 새 개념을 동시에 배우지 않는다.

---

## 11. 환경과 개발 습관

### 11-1. 프로젝트 구조, 패키지, 실행 설정

| 실수 | 왜 문제인가 | 고친 것 |
| --- | --- | --- |
| zip을 풀어 폴더가 한 겹 더 생김 | IntelliJ가 Gradle 프로젝트로 인식 못 함, Actions 경로 복잡 | 내용물만 레포 루트로 |
| 패키지에 `com.` 접두사 | `io.github.아이디`는 `아이디.github.io` 주소를 뒤집은 것 | `io.github.park_dohyun` |
| 패키지를 바꾼 뒤 예전 실행 설정으로 실행 | `ClassNotFoundException: com.io...` | 실행 설정 삭제 후 main의 ▶로 새로 실행 |
| 다른 프로젝트의 `PageResponse`를 쓰려 함 | 프로젝트끼리 클래스가 공유되지 않음 | 이 프로젝트 `global.dto`에 새로 만듦 |

### 11-2. 실행해 보지 않고 커밋하고 질문했다

**무엇을 했나** 매핑이 겹쳐서 앱이 아예 안 뜨는 상태, 세미콜론이 빠진 상태로 커밋한 적이 있다. 리뷰에서 나온 버그의 대부분은 Swagger로 요청 한 번이면 보이는 것이었다.

**왜 문제인가**
- 코드를 읽어서 찾는 것보다 **실행해서 보는 것**이 훨씬 빠르고 정확하다.
- 깨진 상태로 커밋하면, 나중에 기록을 되돌아볼 때 어느 커밋이 동작했는지 알 수 없다.

**기억할 원칙: 작성 → 실행 → 확인 → 커밋 → 질문**
- 실행하면 콘솔에 `Started ...`가 나오는지 본다. 빨간 에러면 맨 아래 `Caused by:` 줄을 읽는다.
- 확인 요청은 **정상 1개 + 에러 1개 + 경계값 1개** 이상.
- 응답의 상태 코드와 `code`를 둘 다 본다.
- 변경 API는 **다시 조회**해서 DB에 반영됐는지 본다.

### 11-3. 여러 기능을 동시에 반쯤 만들었다

**무엇을 했나** 대출하기를 만들다가 책 검색, 대출 목록으로 넘어가서 세 군데가 모두 미완성이었던 적이 있다.

**왜 문제인가** 에러가 나면 어느 기능 때문인지 구분하기 어렵고, 쉬었다 돌아오면 어디까지 했는지 잊는다.

**기억할 원칙** 기능 하나를 **Swagger 확인 + 커밋까지** 끝내고 다음으로 넘어간다.

### 11-4. 커밋 메시지

`temp`, `임시 저장`으로는 나중에 무엇을 했는지 알 수 없었다. 며칠 쉬고 돌아왔을 때 `git log`만으로 진행 상황을 파악할 수 없었다.

**기억할 원칙** `feat: 대출하기 API (F7)`, `fix: 연장 시 에러 코드 수정`처럼 **종류 + 무엇을**. 한 커밋에는 한 가지 목적.

---

## 일부러 남겨 둔 것 (다음 프로젝트와 비교용)

이번 프로젝트에서는 아래 정리를 하지 않고 남겨 두었다. 다음 프로젝트에서 처음부터 지켜지는지 본다.

- [ ] 메서드 이름 소문자 동사 (`Returned`, `Extend`, `returned()`)
- [ ] `Book.update()`의 `if` 중괄호
- [ ] 메시지: isbn "13자 여야" → "숫자 13자리여야", bookId `@NotNull` "책은 필수" → "도서 ID는 필수"
- [ ] 안 쓰는 import, 빈 `LoanExtendedRequest`
- [ ] 핸들러 메서드 이름 `handleValidation` 두 개 (파라미터 검증용은 `handleParamValidation`)
- [ ] 서비스 주석 "무엇 + 왜"

---

## 다음 프로젝트에서 지킬 체크리스트

- [ ] 요청 DTO는 id만 받는다. 엔티티 조회는 서비스에서 `findById` + `orElseThrow`
- [ ] 값을 바꾸는 서비스 메서드에는 `@Transactional`
- [ ] 연관관계는 `@ManyToOne(fetch = LAZY)` + `@JoinColumn`
- [ ] enum은 `@Enumerated(EnumType.STRING)`
- [ ] 계산할 수 있는 값은 저장하지 않는다
- [ ] 서비스 검사 순서: 존재(404) → 입력(400) → 상태(409)
- [ ] 날짜, 숫자 비교는 평범한 값 / 경계값 / 경계 + 1로 확인
- [ ] 서버가 정할 값은 파라미터로 받지 않는다
- [ ] 선택 파라미터는 `required = false` 또는 `defaultValue`
- [ ] 서비스 예외는 `BusinessException(ErrorCode)`만
- [ ] 새 API 주소가 기존 주소와 겹치지 않는지 확인
- [ ] 블록을 복사하면 조건, 에러 코드, 주석 세 곳 확인
- [ ] 새 쿼리는 H2에서 SQL로 먼저
- [ ] 작성 → 실행 → Swagger 확인(본문의 code까지) → 커밋 → 질문
- [ ] 기능 하나씩 끝내고 다음으로
- [ ] 커밋 메시지는 "종류: 무엇을"