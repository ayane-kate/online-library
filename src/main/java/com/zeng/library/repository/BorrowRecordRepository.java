package com.zeng.library.repository;

import com.zeng.library.model.BorrowRecord;
import com.zeng.library.model.BorrowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    boolean existsByUserIdAndBookIdAndStatus(Long userId, Long bookId, BorrowStatus status);

    boolean existsByBookIdAndStatus(Long bookId, BorrowStatus status);

    List<BorrowRecord> findByUserIdOrderByBorrowedAtDesc(Long userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM BorrowRecord b WHERE b.book.id = :bookId")
    void deleteByBookId(@Param("bookId") Long bookId);
}
