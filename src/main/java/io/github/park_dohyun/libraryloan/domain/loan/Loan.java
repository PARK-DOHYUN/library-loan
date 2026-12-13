package io.github.park_dohyun.libraryloan.domain.loan;

import io.github.park_dohyun.libraryloan.domain.book.Book;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 어떤 책을 빌렸는지
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Book book;

    // 대출자 이름
    @Column(nullable = false, length = 20)
    private String borrowerName;

    // 대출한 날짜
    @Column(nullable = false)
    private LocalDate loanDate;

    // 반납 예정일
    @Column(nullable = false)
    private  LocalDate dueDate;

    // 반납일
    @Column(nullable = true)
    private LocalDate returnedDate;

    // 대출 상태
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private LoanStatus status;

    // 연장 여부
    private boolean extended;

    @Builder
    public Loan(
            Book book,
            String borrowerName,
            LocalDate dueDate
    ){
        this.book = book;
        this.borrowerName = borrowerName;
        this.loanDate = LocalDate.now();
        this.dueDate = dueDate;
        this.returnedDate = null;
        this.status = LoanStatus.ON_LOAN;
        this.extended = false;
    }

    public void returned(){
        this.status = LoanStatus.RETURNED;
        this.returnedDate = LocalDate.now();
    }

    public void extend(){
        this.extended = true;
        this.dueDate = this.dueDate.plusDays(7);
    }

    public boolean isOverdue(){
        return (this.dueDate.isBefore(LocalDate.now()) && status == LoanStatus.ON_LOAN);
    }
}
