package io.github.park_dohyun.libraryloan.domain.loan;

import io.github.park_dohyun.libraryloan.domain.book.dto.PopularBookResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {
    private final LoanService loanService;

    @GetMapping("/popular-books")
    public List<PopularBookResponse> popularBooks(
            @RequestParam(defaultValue = "5") @Min(1) @Max(20)
            int limit){
        return loanService.findPopularBooks(limit);
    }
}
