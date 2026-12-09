package io.github.park_dohyun.libraryloan.domain.loan;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    // 특정 도서의 ON_LOAN 상태가 존재한지 확인
    boolean existsByBookIdAndStatus(Long bookId, LoanStatus status);

    // 책 ID
    Page<Loan> findAllByBookId(Long bookId,Pageable pageable);

    // 상태
    Page<Loan> findAllByStatus(LoanStatus status, Pageable pageable);

    // 대출자
    Page<Loan> findAllByBorrowerName(String borrowerName, Pageable pageable);

    Page<Loan> findAllByStatusAndBorrowerName(LoanStatus status, String borrowerName, Pageable pageable);


}
