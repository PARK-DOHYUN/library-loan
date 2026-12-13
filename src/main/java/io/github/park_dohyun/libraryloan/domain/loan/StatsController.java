package io.github.park_dohyun.libraryloan.domain.loan;

import io.github.park_dohyun.libraryloan.domain.book.dto.PopularBookResponse;
import io.github.park_dohyun.libraryloan.global.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {
    private final LoanService loanService;

    @GetMapping("/popular-books")
    public List<PopularBookResponse> popularBooks(@RequestParam int limit){
        return loanService.findPopularBook(limit);
    }
}
