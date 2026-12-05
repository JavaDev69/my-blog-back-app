package ru.yandex.practicum.blog.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * @author Andrew Vilkov
 * @created 04.12.2026 - 15:06
 * @project my-blog-back-app
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class ForbiddenOperationException extends BlogAppException {
    public ForbiddenOperationException(String message) {
        super(message);
    }
}
