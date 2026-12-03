package ru.yandex.practicum.blog.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * @author Andrew Vilkov
 * @created 02.12.2026 - 12:02
 * @project my-blog-back-app
 */
@ResponseStatus(value = HttpStatus.NOT_FOUND, reason = "Картинка для поста не найдена")
public class PostImageNotFoundException extends BlogAppException {

    public PostImageNotFoundException(Long id) {
        super("Картинка для поста с id '%d' не найдена.".formatted(id));
    }
}
