package io.github.park_dohyun.libraryloan.domain.loan;

import io.github.park_dohyun.libraryloan.domain.book.dto.PopularBookResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    boolean existsByBookId(Long bookId);

    // 특정 도서의 ON_LOAN 상태가 존재한지 확인
    boolean existsByBookIdAndStatus(Long bookId, LoanStatus status);

    @Query("""
            SELECT new io.github.park_dohyun.libraryloan.domain.book.dto.PopularBookResponse(
                       b.id,b.title,b.author,COUNT(l)
                       )
            FROM Loan l JOIN l.book b
            GROUP BY b.id, b.title, b.author
            ORDER BY COUNT(l) DESC, b.id ASC
           """)
    List<PopularBookResponse> findPopularBooks(Pageable pageable);

    // 책 ID
    Page<Loan> findAllByBookId(Long bookId,Pageable pageable);

    // 상태
    Page<Loan> findAllByStatus(LoanStatus status, Pageable pageable);

    // 대출자
    Page<Loan> findAllByBorrowerName(String borrowerName, Pageable pageable);

    Page<Loan> findAllByStatusAndBorrowerName(LoanStatus status, String borrowerName, Pageable pageable);

    Page<Loan> findAllByStatusAndDueDateBefore(LoanStatus status, LocalDate dueDate,Pageable pageable);

}
