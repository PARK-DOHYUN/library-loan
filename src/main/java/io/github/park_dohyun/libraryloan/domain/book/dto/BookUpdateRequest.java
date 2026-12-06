package io.github.park_dohyun.libraryloan.domain.book.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookUpdateRequest(
        @Pattern(regexp = ".*\\S.*",message = "제목은 빈 값일 수 없습니다.")
        @Size(max = 100, message = "제목은 100자 이하여야 합니다.")
        String title,

        @Pattern(regexp = ".*\\S.*",message = "저자는 빈 값일 수 없습니다.")
        @Size(max = 50, message = "저자는 50자 이하여야 합니다.")
        String author
) {
}
