package io.github.park_dohyun.libraryloan.domain.loan;

import io.github.park_dohyun.libraryloan.domain.book.Book;
import io.github.park_dohyun.libraryloan.domain.book.BookService;
import io.github.park_dohyun.libraryloan.domain.loan.dto.LoanRequest;
import io.github.park_dohyun.libraryloan.domain.loan.dto.LoanResponse;
import io.github.park_dohyun.libraryloan.global.dto.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;
    private final BookService bookService;

    @PostMapping("/{id}")
    public ResponseEntity<LoanResponse> create(
            @RequestBody @Valid LoanRequest request,
            @PathVariable Long id){
        LoanResponse response = loanService.create(request,id);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public LoanResponse findById(
            @PathVariable Long id){
        return loanService.findById(id);
    }

    @GetMapping
    public PageResponse<LoanResponse> findAll(
            @RequestParam LoanStatus status,
            @RequestParam String borrowerName,
            @PageableDefault(size = 10) Pageable pageable
    ){
        return PageResponse.from(loanService.findAll(status,borrowerName,pageable));
    }

    @PatchMapping("/{id}/return")
    public LoanResponse Returned(
            @PathVariable Long id){
        return loanService.Returned(id);
    }

    @PatchMapping("/{id}/extend")
    public LoanResponse Extend(
            @PathVariable Long id){
        return loanService.Extend(id);
    }


}
