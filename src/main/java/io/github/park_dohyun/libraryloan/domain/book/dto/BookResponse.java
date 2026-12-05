package io.github.park_dohyun.libraryloan.domain.book.dto;

import io.github.park_dohyun.libraryloan.domain.book.Book;
import io.github.park_dohyun.libraryloan.domain.loan.Loan;

import java.time.LocalDateTime;

public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static BookResponse from(Book book){
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }
}
