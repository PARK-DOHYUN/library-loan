package io.github.park_dohyun.libraryloan.domain.book.dto;

import io.github.park_dohyun.libraryloan.domain.book.Book;

public record PopularBookResponse(
        Long bookId,
        String title,
        String author,
        Long loanCount
) {
}
