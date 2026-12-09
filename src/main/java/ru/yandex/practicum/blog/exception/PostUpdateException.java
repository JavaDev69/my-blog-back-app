package ru.yandex.practicum.blog.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * @author Andrew Vilkov
 * @created 02.12.2026 - 12:02
 * @project my-blog-back-app
 */
@ResponseStatus(value = HttpStatus.BAD_REQUEST, reason = "Ошибка при обновлении поста")
public class PostUpdateException extends BlogAppException {

    public PostUpdateException(Long id) {
        super("Ошибка при обновлении поста с id '%d'.".formatted(id));
    }
}
