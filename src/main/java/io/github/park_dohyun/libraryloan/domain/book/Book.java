package io.github.park_dohyun.libraryloan.domain.book;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book {

    // DB 번호
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 책 제목
    @Column(nullable = false, length = 100)
    private String title;

    // 저자
    @Column(nullable = false, length = 50)
    private  String author;

    // 책 고유 번호
    @Column(nullable = false, length = 13,unique = true)
    private String isbn;

    // 등록 날짜
    @CreationTimestamp
    @Column(nullable = false)
    private LocalDateTime createdAt;

    // 갱신 날짜
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Book(String  title,
                String author,
                String isbn){
        this.title = title;
        this.author = author;
        this.isbn = isbn;
    }

    public void update(String  title,
                String author){
        if(title != null)
            this.title = title;
        if(author != null)
        this.author = author;
    }
}
