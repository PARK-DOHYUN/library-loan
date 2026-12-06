package io.github.park_dohyun.libraryloan.domain.loan;

import io.github.park_dohyun.libraryloan.domain.loan.dto.LoanRequest;
import io.github.park_dohyun.libraryloan.domain.loan.dto.LoanResponse;
import io.github.park_dohyun.libraryloan.global.exception.BusinessException;
import io.github.park_dohyun.libraryloan.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LoanService {

    private final LoanRepository repository;

    public LoanResponse create(LoanRequest request){

        Loan saved = repository.save(request.Loaned());

        return LoanResponse.from(saved);
    }

    // 조회

    private Loan getLoan(Long id){
        return  repository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.LOAN_NOT_FOUND));
    }

    // 단건 조회
    public LoanResponse findById(Long id){
        Loan loan = getLoan(id);
        return LoanResponse.from(loan);
    }

    // 페이징




    // 반납
    public LoanResponse Returned(Long id){
        Loan loan = getLoan(id);
        loan.Returned();
        return LoanResponse.from(loan);
    }

    // 연장
    public LoanResponse Extend(Long id){
        Loan loan = getLoan(id);
        loan.Extend();
        return LoanResponse.from(loan);
    }


}
