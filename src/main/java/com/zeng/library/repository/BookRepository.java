package com.zeng.library.repository;

import com.zeng.library.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("""
            SELECT b FROM Book b
            WHERE (:q IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(b.author) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(COALESCE(b.isbn, '')) LIKE LOWER(CONCAT('%', :q, '%')))
              AND (:category IS NULL OR b.category = :category)
            ORDER BY b.id DESC
            """)
    List<Book> search(@Param("q") String q, @Param("category") String category);
}
