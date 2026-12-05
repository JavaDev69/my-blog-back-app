package ru.yandex.practicum.blog.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * @author Andrew Vilkov
 * @created 02.12.2026 - 12:02
 * @project my-blog-back-app
 */
@ResponseStatus(value = HttpStatus.NOT_FOUND, reason = "Пост не найден")
public class PostNotFoundException extends BlogAppException {

    public PostNotFoundException(Long id) {
        super("Пост с id '%d' не найден.".formatted(id));
    }
}
