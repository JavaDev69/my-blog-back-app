package ru.yandex.practicum.blog.exception;

/**
 * @author Andrew Vilkov
 * @created 02.12.2026 - 12:02
 * @project my-blog-back-app
 */
public class BlogAppException extends RuntimeException {
    public BlogAppException(String message) {
        super(message);
    }

    public BlogAppException(String message, Exception e) {
        super(message, e);
    }
}
