package io.github.park_dohyun.libraryloan.domain.book.dto;

import io.github.park_dohyun.libraryloan.domain.book.Book;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookCreateRequest(
        @NotBlank(message = "제목은 필수입니다.")
        @Size(max = 100, message = "제목은 100자 이하여야 합니다.")
        String title,

        @NotBlank(message = "저자는 필수입니다.")
        @Size(max = 50, message = "저자는 50자 이하여야 합니다.")
        String author,

        @NotBlank(message = "isbn은 필수입니다.")
        @Pattern(regexp = "^\\d{13}$", message = "isbn은 13자 여야 합니다.")
        String isbn
) {
    public Book toEntity(){
        return Book.builder()
                .title(title)
                .author(author)
                .isbn(isbn)
                .build();
    }
}
