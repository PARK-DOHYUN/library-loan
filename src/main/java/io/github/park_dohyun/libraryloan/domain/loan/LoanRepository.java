package io.github.park_dohyun.libraryloan.domain.loan;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    // 상태
    Page<Loan> findAllByStatus(LoanStatus status, Pageable pageable);

    // 대출자
    Page<Loan> findAllByBorrowerName(String borrowerName, Pageable pageable);


    Page<Loan> findAllByStatusAndBorrowerName(LoanStatus status, String borrowerName, Pageable pageable);
}
