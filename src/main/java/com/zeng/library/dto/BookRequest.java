package com.zeng.library.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookRequest(
        @NotBlank(message = "书名不能为空") String title,
        @NotBlank(message = "作者不能为空") String author,
        String isbn,
        @NotBlank(message = "分类不能为空") String category,
        @NotNull(message = "册数不能为空") @Min(value = 1, message = "册数至少为 1") Integer totalCopies,
        String description
) {
}
