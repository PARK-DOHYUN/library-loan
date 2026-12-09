package io.github.park_dohyun.libraryloan.domain.loan;

import io.github.park_dohyun.libraryloan.domain.book.Book;
import io.github.park_dohyun.libraryloan.domain.book.BookRepository;
import io.github.park_dohyun.libraryloan.domain.loan.dto.LoanRequest;
import io.github.park_dohyun.libraryloan.domain.loan.dto.LoanResponse;
import io.github.park_dohyun.libraryloan.global.exception.BusinessException;
import io.github.park_dohyun.libraryloan.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LoanService {

    private final LoanRepository repository;
    private final BookRepository bookRepository;

    @Transactional
    public LoanResponse create(LoanRequest request) {
        Book book = bookRepository.findById(request.bookId()).orElseThrow(() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND));

        // R2: 반납 예정일은 대출일로 부터 14일 이내
        if(request.dueDate().isAfter(LocalDate.now().plusDays(14))){
            throw new BusinessException(ErrorCode.INVALID_DUE_DATE);
        }

        // R3: 한 책은 동시에 한 건만 대출
        boolean exists = repository.existsByBookIdAndStatus(request.bookId(),LoanStatus.ON_LOAN);

        if(exists){
            throw new BusinessException(ErrorCode.BOOK_ALREADY_ON_LOAN);
        }

        Loan saved = repository.save(request.toEntity(book));

        return LoanResponse.from(saved);
    }

    // 조회

    private Loan getLoan(Long id) {
        return repository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.LOAN_NOT_FOUND));
    }

    // 단건 조회
    public LoanResponse findById(Long id) {
        Loan loan = getLoan(id);
        return LoanResponse.from(loan);
    }

    public Page<LoanResponse> findAllByBookId(Long id, Pageable pageable) {
        Book book = bookRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND));
        Page<Loan> loans = repository.findAllByBookId(book.getId(),pageable);
        return loans.map(LoanResponse::from);
    }

    public Page<LoanResponse> findAllByStatusAndDueDate(LoanStatus status,LocalDate dueDate, Pageable pageable){
       Page<Loan> loans = repository.findAllByStatusAndDueDateBefore(status,dueDate,pageable);

        return loans.map(LoanResponse::from);
    }

    // 페이징
    public Page<LoanResponse> findAll(LoanStatus loanstatus, String borrowerName, Pageable pageable) {

        boolean status = loanstatus != null;
        boolean name = borrowerName != null && !borrowerName.isBlank();

        Page<Loan> loans;

        if (status && name) {
            loans = repository.findAllByStatusAndBorrowerName(loanstatus, borrowerName, pageable);
        } else if (status) {
            loans = repository.findAllByStatus(loanstatus, pageable);
        } else if (name) {
            loans = repository.findAllByBorrowerName(borrowerName, pageable);
        } else {
            loans = repository.findAll(pageable);
        }

        return loans.map(LoanResponse::from);
    }


    // 반납
    public LoanResponse Returned(Long id) {
        Loan loan = getLoan(id);
        loan.returned();
        return LoanResponse.from(loan);
    }

    // 연장
    public LoanResponse Extend(Long id) {
        Loan loan = getLoan(id);
        loan.extend();
        return LoanResponse.from(loan);
    }


}
