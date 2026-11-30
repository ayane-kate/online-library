package com.zeng.library.web;

import com.zeng.library.dto.BookRequest;
import com.zeng.library.dto.BookView;
import com.zeng.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookApiController {

    private final BookService books;

    public BookApiController(BookService books) {
        this.books = books;
    }

    @GetMapping
    public List<BookView> list(@RequestParam(required = false) String q,
                               @RequestParam(required = false) String category) {
        return books.search(q, category);
    }

    @GetMapping("/{id}")
    public BookView get(@PathVariable Long id) {
        return books.get(id);
    }

    @PostMapping
    public BookView create(@Valid @RequestBody BookRequest request) {
        return books.create(request);
    }

    @PutMapping("/{id}")
    public BookView update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return books.update(id, request);
    }

    @DeleteMapping("/{id}")
    public Map<String, Boolean> delete(@PathVariable Long id) {
        books.delete(id);
        return Map.of("ok", true);
    }
}
