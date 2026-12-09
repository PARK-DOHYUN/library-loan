package io.github.park_dohyun.libraryloan.domain.loan.dto;

import io.github.park_dohyun.libraryloan.domain.book.Book;
import io.github.park_dohyun.libraryloan.domain.loan.Loan;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record LoanRequest(
        @NotNull(message = "책은 필수입니다.")
        @Positive(message = "도서 ID는 1 이상이여야 합니다.")
        Long bookId,

        @NotBlank(message = "대출자는 필수입니다.")
        @Size(max = 20, message = "대출자는 20자 이하여야 합니다.")
        String borrowerName,

        @NotNull(message = "반납 예정일는 필수입니다.")
        @Future(message = "반납 예정일은 미래여야 합니다.")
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
