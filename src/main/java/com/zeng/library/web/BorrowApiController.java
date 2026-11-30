package com.zeng.library.web;

import com.zeng.library.dto.BorrowRequest;
import com.zeng.library.dto.BorrowView;
import com.zeng.library.service.BorrowService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/borrows")
public class BorrowApiController {

    private final BorrowService borrows;

    public BorrowApiController(BorrowService borrows) {
        this.borrows = borrows;
    }

    @GetMapping
    public List<BorrowView> mine(HttpSession session) {
        return borrows.listMine(userId(session));
    }

    @PostMapping
    public BorrowView create(@Valid @RequestBody BorrowRequest request, HttpSession session) {
        return borrows.borrow(userId(session), request.bookId());
    }

    @PostMapping("/{id}/return")
    public BorrowView giveBack(@PathVariable Long id, HttpSession session) {
        return borrows.giveBack(userId(session), id);
    }

    private Long userId(HttpSession session) {
        Object value = session.getAttribute("userId");
        if (!(value instanceof Long id)) {
            throw new IllegalArgumentException("请先登录");
        }
        return id;
    }
}
