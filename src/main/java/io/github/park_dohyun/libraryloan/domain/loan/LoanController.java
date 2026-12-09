package io.github.park_dohyun.libraryloan.domain.loan;

import io.github.park_dohyun.libraryloan.domain.loan.dto.LoanRequest;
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

import java.time.LocalDate;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    public ResponseEntity<LoanResponse> create(
            @RequestBody @Valid LoanRequest request){
        LoanResponse response = loanService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public LoanResponse findById(
            @PathVariable Long id){
        return loanService.findById(id);
    }

    @GetMapping
    public PageResponse<LoanResponse> findAll(
            @RequestParam(required = false) LoanStatus status,
            @RequestParam(required = false) String borrowerName,
            // 기본값: 한 페이지 10개, id 내림차순(최신순)
            // 클라이언트가 ?sort=title,asc를 보내면 그게 우선, 안 보내면 이 기본값 사용
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ){
        return PageResponse.from(loanService.findAll(status,borrowerName,pageable));
    }

    @GetMapping("/overdue")
    public PageResponse<LoanResponse> findAllbyStatusAndDueDateBefore(
            @RequestParam(required = false) LoanStatus status,
            @RequestParam(required = false) LocalDate dueDate,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ){
        return PageResponse.from(loanService.findAllByStatusAndDueDate(status,dueDate,pageable));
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
