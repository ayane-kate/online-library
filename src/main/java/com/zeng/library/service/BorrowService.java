package com.zeng.library.service;

import com.zeng.library.dto.BorrowView;
import com.zeng.library.model.Book;
import com.zeng.library.model.BorrowRecord;
import com.zeng.library.model.BorrowStatus;
import com.zeng.library.model.User;
import com.zeng.library.repository.BookRepository;
import com.zeng.library.repository.BorrowRecordRepository;
import com.zeng.library.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BorrowService {

    private final BorrowRecordRepository records;
    private final BookRepository books;
    private final UserRepository users;

    public BorrowService(BorrowRecordRepository records, BookRepository books, UserRepository users) {
        this.records = records;
        this.books = books;
        this.users = users;
    }

    public List<BorrowView> listMine(Long userId) {
        return records.findByUserIdOrderByBorrowedAtDesc(userId).stream().map(BorrowView::from).toList();
    }

    @Transactional
    public BorrowView borrow(Long userId, Long bookId) {
        Book book = books.findById(bookId).orElseThrow(() -> new IllegalArgumentException("图书不存在"));
        if (book.getAvailableCopies() <= 0) {
            throw new IllegalArgumentException("库存不足");
        }
        if (records.existsByUserIdAndBookIdAndStatus(userId, bookId, BorrowStatus.BORROWED)) {
            throw new IllegalArgumentException("你已借阅该书且尚未归还");
        }
        User user = users.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        BorrowRecord record = new BorrowRecord();
        record.setUser(user);
        record.setBook(book);
        record.setBorrowedAt(LocalDateTime.now());
        record.setDueAt(LocalDate.now().plusDays(14));
        record.setStatus(BorrowStatus.BORROWED);
        return BorrowView.from(records.save(record));
    }

    @Transactional
    public BorrowView giveBack(Long userId, Long recordId) {
        BorrowRecord record = records.findById(recordId).orElseThrow(() -> new IllegalArgumentException("借阅记录不存在"));
        if (!record.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("只能归还自己的借阅");
        }
        if (record.getStatus() == BorrowStatus.RETURNED) {
            throw new IllegalArgumentException("这本书已经归还");
        }
        record.setStatus(BorrowStatus.RETURNED);
        record.setReturnedAt(LocalDateTime.now());
        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        return BorrowView.from(record);
    }
}
