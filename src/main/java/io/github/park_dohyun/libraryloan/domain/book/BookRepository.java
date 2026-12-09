package io.github.park_dohyun.libraryloan.domain.book;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


public interface BookRepository extends JpaRepository<Book, Long> {


    /*
        existsBy...() : 중복 검사, 존재 여부 확인
        findBy...() : 데이터 조회, 상세 정보 확인
        countBy...() : 조건에 맞는 데이터 개수 확인
        deleteBy...() : 조건에 맞는 데이터 삭제
     */
    // ISBN을 가진 도서가 존재하는지 확인 하는 메서드
    boolean existsByIsbn(String isbn);



    Page<Book> findAllByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase (String titleKeyword, String authorKeyword, Pageable pageable);

}
