package io.github.park_dohyun.libraryloan.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/*
    프로젝트에서 사용하는 모든 에러 목록
    에러이름(내가 정의)(응답 상태 코드, 고유 코드(내가 정의), 메세지(설명))

    400: BAD_REQUEST            요청값이나 형식이 잘못됨
    401: UNAUTHORIZED           로그인 안 함, 누군지 모름
    403: FORBIDDEN              권한 없음
    404: NOT_FOUND              찾는 것이 없음
    405: METHOD_NOT_ALLOWED     URL은 있는데 그 메서드는 안됨 ex) api 주소가 존재하나 메서드가 다름
    409: CONFLICT               지금 상태와 충돌해서 못 함 ex) 이미 가입된 이메일
    500: INTERNAL_SERVER_ERROR  요청은 정상이나 서버가 처리를 못 함
*/

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // 공통 에러 코드
    INVALID_INPUT(HttpStatus.BAD_REQUEST,"C001","입력값이 올바르지 않습니다."),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "C002", "요청한 주소를 찾을 수 없습니다."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "C003", "지원하지 않는 HTTP 메서드입니다."),

    // 400
    INVALID_DUE_DATE(HttpStatus.BAD_REQUEST,"L001","반납 예정일은 대출일로부터 14일 이내여야 합니다."),
    INVALID_PARAMETER(HttpStatus.BAD_REQUEST,"C004", "요청 파라미터의 형식이 올바르지 않습니다"),
    INVALID_REQUEST_BODY(HttpStatus.BAD_REQUEST,"C005","요청 본문의 형식이 올바르지 않습니다."),

    //404
    BOOK_NOT_FOUND(HttpStatus.NOT_FOUND,"B001","존재하지 않는 도서입니다."),
    LOAN_NOT_FOUND(HttpStatus.NOT_FOUND,"L002","존재하지 않는 대출 기록입니다."),

    // 409
    DUPLICATE_ISBN(HttpStatus.CONFLICT,"B002","이미 등록된 ISBN입니다."),
    BOOK_ALREADY_ON_LOAN(HttpStatus.CONFLICT,"B003","이미 대출 중인 도서입니다."),
    BOOK_HAS_LOAN_HISTORY(HttpStatus.CONFLICT,"B004","대출 기록이 있는 도서는 삭제할 수 없습니다."),
    LOAN_ALREADY_RETURNED(HttpStatus.CONFLICT,"L003","이미 반납된 대출입니다."),
    LOAN_ALREADY_EXTENDED(HttpStatus.CONFLICT,"L004","대출 연장은 한 번만 가능합니다."),
    LOAN_OVERDUE(HttpStatus.CONFLICT,"L005","연체 중인 대출은 연장할 수 없습니다."),

    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "C999", "서버 오류가 발생했습니다.");

    // 필드
    private final HttpStatus status;        // HTTP 상태 코드
    private final String code;              // 고유 코드, 프론트가 이걸로 분기
    private final String message;           // 사용자에게 보여줄 메세지
}
