package io.github.park_dohyun.libraryloan.domain.loan;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    // 대출자 이름 검색
    Page<Loan> findAllByBorrowerNameContaining (String keyword, Pageable pageable);

    // 대출 상태 검색
    Page<Loan> findAllByStatusContaining (LoanStatus loanStatus,Pageable pageable);

}
