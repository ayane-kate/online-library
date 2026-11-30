package com.zeng.library;

import com.zeng.library.dto.BookRequest;
import com.zeng.library.dto.BookView;
import com.zeng.library.dto.BorrowView;
import com.zeng.library.service.AuthService;
import com.zeng.library.service.BookService;
import com.zeng.library.service.BorrowService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LibraryServiceTest {

    @Autowired
    private AuthService auth;

    @Autowired
    private BookService books;

    @Autowired
    private BorrowService borrows;

    @Test
    void registersUserAndRejectsDuplicate() {
        String name = uniqueName();
        auth.register(name, "secret1", "读者");
        assertThrows(IllegalArgumentException.class, () -> auth.register(name, "secret1", "读者"));
    }

    @Test
    void loginFailsWithWrongPassword() {
        String name = uniqueName();
        auth.register(name, "secret1", "读者");
        assertThrows(IllegalArgumentException.class, () -> auth.login(name, "wrong-password"));
    }

    @Test
    void searchesBooksByKeyword() {
        List<BookView> found = books.search("算法", null);
        assertFalse(found.isEmpty());
        assertTrue(found.stream().anyMatch(book -> book.title().contains("算法")));
    }

    @Test
    void createsAndUpdatesBook() {
        BookView created = books.create(new BookRequest("测试图书", "测试作者", "9780000000001", "科学", 3, "说明"));
        assertEquals(3, created.availableCopies());
        BookView updated = books.update(created.id(), new BookRequest("测试图书改", "测试作者", "9780000000001", "科学", 5, "新说明"));
        assertEquals("测试图书改", updated.title());
        assertEquals(5, updated.totalCopies());
        assertEquals(5, updated.availableCopies());
    }

    @Test
    void borrowDecreasesStock() {
        BookView book = firstAvailable();
        int before = book.availableCopies();
        Long userId = auth.register(uniqueName(), "secret1", "读者").getId();
        borrows.borrow(userId, book.id());
        assertEquals(before - 1, books.get(book.id()).availableCopies());
    }

    @Test
    void rejectsBorrowWhenOutOfStock() {
        BookView book = books.create(new BookRequest("仅一册", "作者", null, "文学", 1, ""));
        Long first = auth.register(uniqueName(), "secret1", "甲").getId();
        Long second = auth.register(uniqueName(), "secret1", "乙").getId();
        borrows.borrow(first, book.id());
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> borrows.borrow(second, book.id()));
        assertEquals("库存不足", error.getMessage());
    }

    @Test
    void rejectsDuplicateActiveBorrow() {
        BookView book = books.create(new BookRequest("不可重复借", "作者", null, "文学", 2, ""));
        Long userId = auth.register(uniqueName(), "secret1", "读者").getId();
        borrows.borrow(userId, book.id());
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> borrows.borrow(userId, book.id()));
        assertEquals("你已借阅该书且尚未归还", error.getMessage());
    }

    @Test
    void returnRestoresStock() {
        BookView book = books.create(new BookRequest("归还测试", "作者", null, "历史", 2, ""));
        Long userId = auth.register(uniqueName(), "secret1", "读者").getId();
        BorrowView record = borrows.borrow(userId, book.id());
        borrows.giveBack(userId, record.id());
        assertEquals(2, books.get(book.id()).availableCopies());
    }

    @Test
    void dueDateIsFourteenDays() {
        BookView book = firstAvailable();
        Long userId = auth.register(uniqueName(), "secret1", "读者").getId();
        BorrowView record = borrows.borrow(userId, book.id());
        assertEquals(LocalDate.now().plusDays(14).toString(), record.dueAt());
    }

    @Test
    void rejectsDeleteWhenBorrowed() {
        BookView book = books.create(new BookRequest("借出后不能删", "作者", null, "计算机", 1, ""));
        Long userId = auth.register(uniqueName(), "secret1", "读者").getId();
        borrows.borrow(userId, book.id());
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> books.delete(book.id()));
        assertEquals("仍有未归还记录，不能删除", error.getMessage());
    }

    private BookView firstAvailable() {
        return books.search(null, null).stream()
                .filter(book -> book.availableCopies() > 0)
                .findFirst()
                .orElseThrow();
    }

    private String uniqueName() {
        String raw = Long.toUnsignedString(System.nanoTime(), 36);
        return ("u" + raw).substring(0, 8);
    }
}
