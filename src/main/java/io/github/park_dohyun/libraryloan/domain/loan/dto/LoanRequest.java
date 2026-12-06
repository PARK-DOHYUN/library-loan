package io.github.park_dohyun.libraryloan.domain.loan.dto;

import io.github.park_dohyun.libraryloan.domain.book.Book;
import io.github.park_dohyun.libraryloan.domain.book.BookRepository;
import io.github.park_dohyun.libraryloan.domain.book.BookService;
import io.github.park_dohyun.libraryloan.domain.book.dto.BookResponse;
import io.github.park_dohyun.libraryloan.domain.loan.Loan;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record LoanRequest(
        @NotNull(message = "")
        Long bookId,

        @NotBlank(message = "")
        @Size(max = 20)
        String borrowerName,

        @NotNull(message = "")
        LocalDate dueDate

) {
    public Loan toEntity(Book book){
        return Loan.builder()
                .book(book)
                .borrowerName(borrowerName)
                .dueDate(dueDate)
                .build();
    }
}
