package ru.yandex.practicum.blog.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * @author Andrew Vilkov
 * @created 02.12.2026 - 12:02
 * @project my-blog-back-app
 */
@ResponseStatus(value = HttpStatus.NOT_FOUND, reason = "Комментарий не найден")
public class CommentNotFoundException extends BlogAppException {

    public CommentNotFoundException(Long postId, Long commentId) {
        super("Комментарий с id '%d' к посту '%d' не найден.".formatted(commentId, postId));
    }
}
