package io.github.park_dohyun.libraryloan.domain.loan.dto;

import io.github.park_dohyun.libraryloan.domain.book.Book;
import io.github.park_dohyun.libraryloan.domain.loan.Loan;
import jakarta.validation.constraints.NotBlank;

public record LoanRequest(
        @NotBlank(message = "")
        Book book,

        @NotBlank(message = "")
        String borrowerName


) {
    public Loan Loaned(){
        return Loan.builder()
                .book(book)
                .borrowerName(borrowerName).build();
    }
}
