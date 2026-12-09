package io.github.park_dohyun.libraryloan.domain.book;

import io.github.park_dohyun.libraryloan.domain.book.dto.BookCreateRequest;
import io.github.park_dohyun.libraryloan.domain.book.dto.BookDetailResponse;
import io.github.park_dohyun.libraryloan.domain.book.dto.BookResponse;
import io.github.park_dohyun.libraryloan.domain.book.dto.BookUpdateRequest;
import io.github.park_dohyun.libraryloan.domain.loan.LoanService;
import io.github.park_dohyun.libraryloan.domain.loan.dto.LoanResponse;
import io.github.park_dohyun.libraryloan.global.dto.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private  final BookService bookService;
    private final LoanService loanService;

    // 도서 등록
    @PostMapping
    public ResponseEntity<BookResponse> create(
            @RequestBody @Valid BookCreateRequest request){
        BookResponse response = bookService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 도서 조회
    @GetMapping("/{id}")
    public BookDetailResponse available(
            @PathVariable Long id){
        return bookService.available(id);
    }

   @GetMapping
    public PageResponse<BookResponse> findAll(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            // 기본값: 한 페이지 10개, id 내림차순(최신순)
            // 클라이언트가 ?sort=title,asc를 보내면 그게 우선, 안 보내면 이 기본값 사용
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
            ){
        return PageResponse.from(bookService.findAll(title,author,pageable));
    }

    @GetMapping("/{id}/loans")
    public PageResponse<LoanResponse> findAllByBookId(
            @PathVariable Long id,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ){
        return PageResponse.from(loanService.findAllByBookId(id,pageable));
    }

    // 도서 갱신
    @PatchMapping("/{id}")
    public BookResponse update(
            @PathVariable  Long id,
            @RequestBody @Valid BookUpdateRequest request){
        return bookService.update(id,request);
    }

    // 도서 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable  Long id){
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
