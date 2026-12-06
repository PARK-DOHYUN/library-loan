package io.github.park_dohyun.libraryloan.domain.loan.dto;

import io.github.park_dohyun.libraryloan.domain.book.dto.BookResponse;
import io.github.park_dohyun.libraryloan.domain.loan.Loan;
import io.github.park_dohyun.libraryloan.domain.loan.LoanStatus;

import java.time.LocalDate;

public record LoanResponse(

        Long id,
        Long bookId,
        String bookTitle,
        String borrowerName,
        LocalDate loanDate,
        LocalDate dueDate,
        LocalDate returnedDate,
        LoanStatus status,
        boolean extended,
        boolean overdue
) {
    public static LoanResponse from(Loan loan){
        return new LoanResponse(
        loan.getId(),
        loan.getBook().getId(),
        loan.getBook().getTitle(),
        loan.getBorrowerName(),
        loan.getLoanDate(),
        loan.getDueDate(),
        loan.getReturnedDate(),
        loan.getStatus(),
        loan.isExtended(),
                loan.isOverdue()
        );
    }

}
