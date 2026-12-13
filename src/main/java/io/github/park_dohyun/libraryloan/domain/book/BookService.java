package io.github.park_dohyun.libraryloan.domain.book;

import io.github.park_dohyun.libraryloan.domain.book.dto.BookCreateRequest;
import io.github.park_dohyun.libraryloan.domain.book.dto.BookDetailResponse;
import io.github.park_dohyun.libraryloan.domain.book.dto.BookResponse;
import io.github.park_dohyun.libraryloan.domain.book.dto.BookUpdateRequest;
import io.github.park_dohyun.libraryloan.domain.loan.LoanRepository;
import io.github.park_dohyun.libraryloan.domain.loan.LoanStatus;
import io.github.park_dohyun.libraryloan.global.exception.BusinessException;
import io.github.park_dohyun.libraryloan.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository repository;
    private final LoanRepository loanRepository;

    // 도서 등록
    @Transactional
    public BookResponse create(BookCreateRequest request){
        // R1: ISBN 중복 검사
        if(repository.existsByIsbn(request.isbn())){
            throw new BusinessException(ErrorCode.DUPLICATE_ISBN);
        }

        Book saved = repository.save(request.toEntity());

        return BookResponse.from(saved);
    }

    // 도서 조회
    private Book getBook(Long id){
        return repository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND));
    }

    // 도서 단건 조회
    public BookDetailResponse findById(Long id) {
        Book book = getBook(id);
        boolean available = !loanRepository.existsByBookIdAndStatus(id, LoanStatus.ON_LOAN);
        return BookDetailResponse.from(book, available);
    }

    // 페이징
    public Page<BookResponse> findAll(String titleKeyword,String authorKeyword, Pageable pageable){
        String title = (titleKeyword == null || titleKeyword.isBlank()) ? "" : titleKeyword;
        String author = (authorKeyword == null || authorKeyword.isBlank()) ? "" : authorKeyword;

        Page<Book> books = repository.findAllByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(title,author,pageable);

        return books.map(BookResponse::from);

    }

    // 도서 수정
    @Transactional
    public BookResponse update(Long id, BookUpdateRequest request){
        Book book = getBook(id);
        book.update(request.title(),request.author());
        repository.flush();
        return BookResponse.from(book);
    }

    // 도서 삭제
    @Transactional
    public void delete(Long id){
        Book book = getBook(id);

        // R4: 대출 기록이 있는 도서는 삭제할 수 없다
        if(loanRepository.existsByBookId(id)){
            throw new BusinessException(ErrorCode.BOOK_HAS_LOAN_HISTORY);
        }

        repository.delete(book);
    }
}
