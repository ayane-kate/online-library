package com.zeng.library.service;

import com.zeng.library.dto.BookRequest;
import com.zeng.library.dto.BookView;
import com.zeng.library.model.Book;
import com.zeng.library.model.BorrowStatus;
import com.zeng.library.repository.BookRepository;
import com.zeng.library.repository.BorrowRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository books;
    private final BorrowRecordRepository borrows;

    public BookService(BookRepository books, BorrowRecordRepository borrows) {
        this.books = books;
        this.borrows = borrows;
    }

    public List<BookView> search(String q, String category) {
        return books.search(blankToNull(q), blankToNull(category)).stream().map(BookView::from).toList();
    }

    public BookView get(Long id) {
        return BookView.from(find(id));
    }

    @Transactional
    public BookView create(BookRequest request) {
        validate(request);
        Book book = new Book();
        apply(book, request, true);
        return BookView.from(books.save(book));
    }

    @Transactional
    public BookView update(Long id, BookRequest request) {
        validate(request);
        Book book = find(id);
        int borrowed = book.getTotalCopies() - book.getAvailableCopies();
        if (request.totalCopies() < borrowed) {
            throw new IllegalArgumentException("总册数不能小于已借出数量（" + borrowed + "）");
        }
        int delta = request.totalCopies() - book.getTotalCopies();
        apply(book, request, false);
        book.setAvailableCopies(book.getAvailableCopies() + delta);
        return BookView.from(book);
    }

    @Transactional
    public void delete(Long id) {
        Book book = find(id);
        if (borrows.existsByBookIdAndStatus(id, BorrowStatus.BORROWED)) {
            throw new IllegalArgumentException("仍有未归还记录，不能删除");
        }
        borrows.deleteByBookId(id);
        books.delete(book);
    }

    private Book find(Long id) {
        return books.findById(id).orElseThrow(() -> new IllegalArgumentException("图书不存在"));
    }

    private void validate(BookRequest request) {
        if (request == null || request.title() == null || request.title().isBlank()) {
            throw new IllegalArgumentException("书名不能为空");
        }
        if (request.author() == null || request.author().isBlank()) {
            throw new IllegalArgumentException("作者不能为空");
        }
        if (request.category() == null || request.category().isBlank()) {
            throw new IllegalArgumentException("分类不能为空");
        }
        if (request.totalCopies() == null || request.totalCopies() < 1) {
            throw new IllegalArgumentException("册数至少为 1");
        }
    }

    private void apply(Book book, BookRequest request, boolean creating) {
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setIsbn(request.isbn() == null || request.isbn().isBlank() ? null : request.isbn().trim());
        book.setCategory(request.category().trim());
        book.setDescription(request.description() == null ? "" : request.description().trim());
        book.setTotalCopies(request.totalCopies());
        if (creating) {
            book.setAvailableCopies(request.totalCopies());
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
