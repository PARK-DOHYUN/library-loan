package io.github.park_dohyun.libraryloan.domain.book.dto;

import io.github.park_dohyun.libraryloan.domain.book.Book;
import io.github.park_dohyun.libraryloan.domain.loan.Loan;

import java.time.LocalDateTime;

public record BookDetailResponse(
        Long id,
        String title,
        String author,
        String isbn,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        boolean available
) {
    public static BookDetailResponse from(Book book, boolean available){
        return new BookDetailResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getCreatedAt(),
                book.getUpdatedAt(),
                available
        );
    }
}
