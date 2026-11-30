package com.zeng.library.dto;

import com.zeng.library.model.Book;

public record BookView(
        Long id,
        String title,
        String author,
        String isbn,
        String category,
        int totalCopies,
        int availableCopies,
        String description
) {

    public static BookView from(Book book) {
        return new BookView(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getCategory(),
                book.getTotalCopies(),
                book.getAvailableCopies(),
                book.getDescription()
        );
    }
}
