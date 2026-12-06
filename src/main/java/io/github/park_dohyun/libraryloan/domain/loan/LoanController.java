package io.github.park_dohyun.libraryloan.domain.loan;

import io.github.park_dohyun.libraryloan.domain.book.Book;
import io.github.park_dohyun.libraryloan.domain.loan.dto.LoanRequest;
import io.github.park_dohyun.libraryloan.domain.loan.dto.LoanResponse;
import io.github.park_dohyun.libraryloan.global.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    public ResponseEntity<LoanResponse> create(LoanRequest request, Book book){
        LoanResponse response = loanService.create(request,book);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    public LoanResponse findById(Long id){
        return loanService.findById(id);
    }

    public PageResponse<LoanResponse> findAll(
            LoanStatus status,
            String borrowerName,
            Pageable pageable
    ){
        return PageResponse.from(loanService.findAll(status,borrowerName,pageable));
    }

    @PatchMapping("/{id}")
    public LoanResponse Returned(Long id){
        return loanService.Returned(id);
    }

    @PatchMapping("/{id}")
    public LoanResponse Extend(Long id){
        return loanService.Extend(id);
    }


}
