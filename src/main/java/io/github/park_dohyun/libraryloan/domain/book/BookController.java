package io.github.park_dohyun.libraryloan.domain.book;

import io.github.park_dohyun.libraryloan.domain.book.dto.BookCreateRequest;
import io.github.park_dohyun.libraryloan.domain.book.dto.BookResponse;
import io.github.park_dohyun.libraryloan.domain.book.dto.BookUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private  final BookService bookService;

    // 도서 등록
    @PostMapping
    public ResponseEntity<BookResponse> create(
            @RequestBody @Valid BookCreateRequest request){
        BookResponse response = bookService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 도서 조회
    @GetMapping("/{id}")
    public BookResponse findById(
            @PathVariable Long id){
        return bookService.findById(id);
    }

    // 도서 갱신
    @PostMapping("/{id}")
    public BookResponse update(
            @PathVariable  Long id,
            @RequestBody @Valid BookUpdateRequest request){
        return bookService.update(id,request);
    }

    // 도서 삭제
    @DeleteMapping("/id")
    public ResponseEntity<BookResponse> delete(
            @PathVariable  Long id){
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
