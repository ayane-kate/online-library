package com.zeng.library.config;

import com.zeng.library.model.Book;
import com.zeng.library.repository.BookRepository;
import com.zeng.library.repository.UserRepository;
import com.zeng.library.service.AuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository users;
    private final BookRepository books;
    private final AuthService auth;

    public DataInitializer(UserRepository users, BookRepository books, AuthService auth) {
        this.users = users;
        this.books = books;
        this.auth = auth;
    }

    @Override
    public void run(String... args) {
        if (!users.existsByUsername("demo")) {
            auth.register("demo", "demo123", "演示读者");
        }
        if (books.count() > 0) {
            return;
        }
        seed("活着", "余华", "9787506365437", "文学", 4, "一部关于命运与承受的长篇。");
        seed("算法导论", "Thomas H. Cormen", "9787111407010", "计算机", 3, "算法课程常用教材，覆盖排序、图和动态规划。");
        seed("深入理解计算机系统", "Randal E. Bryant", "9787111544937", "计算机", 2, "从程序到系统的经典读本。");
        seed("人类简史", "尤瓦尔·赫拉利", "9787508647357", "历史", 3, "从认知革命写到科学革命的通识读物。");
        seed("三体", "刘慈欣", "9787536692930", "文学", 5, "地球文明与三体文明的接触。");
        seed("代码大全", "Steve McConnell", "9787121022982", "计算机", 2, "软件构建实践手册。");
        seed("万历十五年", "黄仁宇", "9787108009821", "历史", 2, "以万历十五年为切口的大历史叙述。");
        seed("时间简史", "史蒂芬·霍金", "9787535732309", "科学", 3, "面向普通读者的宇宙学入门。");
    }

    private void seed(String title, String author, String isbn, String category, int copies, String description) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setCategory(category);
        book.setTotalCopies(copies);
        book.setAvailableCopies(copies);
        book.setDescription(description);
        books.save(book);
    }
}
