package com.zeng.library.dto;

import com.zeng.library.model.BorrowRecord;

import java.time.format.DateTimeFormatter;

public record BorrowView(
        Long id,
        Long bookId,
        String bookTitle,
        String borrowedAt,
        String dueAt,
        String returnedAt,
        String status
) {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static BorrowView from(BorrowRecord record) {
        return new BorrowView(
                record.getId(),
                record.getBook().getId(),
                record.getBook().getTitle(),
                record.getBorrowedAt().format(TIME),
                record.getDueAt().toString(),
                record.getReturnedAt() == null ? null : record.getReturnedAt().format(TIME),
                record.getStatus().name()
        );
    }
}
