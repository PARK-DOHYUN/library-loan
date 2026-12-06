package io.github.park_dohyun.libraryloan.domain.book;

import io.github.park_dohyun.libraryloan.domain.book.dto.BookCreateRequest;
import io.github.park_dohyun.libraryloan.domain.book.dto.BookResponse;
import io.github.park_dohyun.libraryloan.domain.book.dto.BookUpdateRequest;
import io.github.park_dohyun.libraryloan.global.exception.BusinessException;
import io.github.park_dohyun.libraryloan.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Key;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    // 도서 등록
    @Transactional
    public BookResponse create(BookCreateRequest request){
        // ISBN 중복 검사
        if(bookRepository.existsByIsbn(request.isbn())){
            throw new BusinessException(ErrorCode.DUPLICATE_ISBN);
        }

        Book saved = bookRepository.save(request.toEntity());

        return BookResponse.from(saved);
    }

    // 도서 조회
    private Book getBook(Long id){
        return bookRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND));
    }

    // 도서 단건 조회
    public BookResponse findById(Long id){
        return BookResponse.from(getBook(id));
    }

    // 페이징
    public Page<BookResponse> findAll(String titleKeyword,String authorKeyword, Pageable pageable){
        String title = (titleKeyword == null || titleKeyword.isBlank()) ? "" : titleKeyword;
        String author = (authorKeyword == null || authorKeyword.isBlank()) ? "" : authorKeyword;

        Page<Book> books = bookRepository.findAllByTitleContainingIgnoreCaseAndAuthor(title,author,pageable);

        return books.map(BookResponse::from);

    }

    // 도서 수정
    @Transactional
    public BookResponse update(Long id, BookUpdateRequest request){
        Book book = getBook(id);
        book.update(request.title(),request.author());
        bookRepository.flush();
        return BookResponse.from(book);
    }

    // 도서 삭제
    @Transactional
    public void delete(Long id){
        Book book = getBook(id);
        bookRepository.delete(book);
    }
}
