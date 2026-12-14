package ru.yandex.practicum.blog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * @author Andrew Vilkov
 * @created 10.12.2026 - 19:07
 * @project my-blog-back-app
 */
@EnableAspectJAutoProxy
@SpringBootApplication
public class BlogApplication {
    public static void main(String[] args) {
        SpringApplication.run(BlogApplication.class, args);
    }
}
