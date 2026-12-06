package io.github.park_dohyun.libraryloan.domain.loan;

import io.github.park_dohyun.libraryloan.domain.book.Book;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    // 어떤 책을 빌렸는지
    @ManyToOne(fetch = FetchType.LAZY)
    @Column(nullable = false)
    private Book book;

    // 대출자 이름
    @Column(nullable = false, length = 20)
    private String borrowerName;

    // 대출한 날짜
    @CreatedDate
    @Column(nullable = false)
    private LocalDate loanDate;

    // 반납 예정일
    @Column(nullable = false)
    private  LocalDate dueDate;

    // 반납일
    @Column(nullable = true)
    private LocalDate returnDate;

    // 대출 상태
    @Column(nullable = false)
    private LoanStatus status;

    // 연장 여부
    private boolean extended;

    // 연체 상태
    private  boolean overdue;

    @Builder
    public Loan(
            Book book,
            String borrowerName
    ){
        this.book = book;
        this.borrowerName = borrowerName;
        this.returnDate = null;
        this.status = LoanStatus.ON_LOAN;
        this.extended = false;
        this.overdue = false;
    }

    public void Returned(){
        this.status = LoanStatus.RETURNED;
    }

    public void Extend(){
        this.extended = true;
    }

    public void Overdue(){
        this.overdue = true;
    }
}
