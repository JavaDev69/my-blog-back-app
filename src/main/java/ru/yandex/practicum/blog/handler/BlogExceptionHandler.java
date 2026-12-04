package ru.yandex.practicum.blog.handler;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import ru.yandex.practicum.blog.dto.ErrorResponse;
import ru.yandex.practicum.blog.exception.CommentNotFoundException;
import ru.yandex.practicum.blog.exception.ForbiddenOperationException;
import ru.yandex.practicum.blog.exception.PostImageNotFoundException;
import ru.yandex.practicum.blog.exception.PostNotFoundException;

import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

/**
 * @author Andrew Vilkov
 * @created 03.12.2026 - 12:54
 * @project my-blog-back-app
 */
@RestControllerAdvice
public class BlogExceptionHandler {

    @ResponseStatus(NOT_FOUND)
    @ExceptionHandler({
            PostNotFoundException.class,
            PostImageNotFoundException.class,
            CommentNotFoundException.class
    })
    public ErrorResponse notFoundErrorHandler(HttpServletRequest req, Exception e) {
        return getErrorResponse(NOT_FOUND, req, e.getLocalizedMessage());
    }

    @ResponseStatus(BAD_REQUEST)
    @ExceptionHandler({
            IllegalArgumentException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ErrorResponse badRequestErrorHandler(HttpServletRequest req, Exception e) {
        return getErrorResponse(BAD_REQUEST, req, e.getLocalizedMessage());
    }

    @ResponseStatus(FORBIDDEN)
    @ExceptionHandler(ForbiddenOperationException.class)
    public ErrorResponse forbiddenErrorHandler(HttpServletRequest req, Exception e) {
        return getErrorResponse(FORBIDDEN, req, e.getLocalizedMessage());
    }

    @ResponseStatus(INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public ErrorResponse defaultErrorHandler(HttpServletRequest req, Exception e) {
        return getErrorResponse(INTERNAL_SERVER_ERROR, req, INTERNAL_SERVER_ERROR.getReasonPhrase());
    }

    private ErrorResponse getErrorResponse(HttpStatus status, HttpServletRequest req, String message) {

        return ErrorResponse.builder()
                .status(status.value())
                .errorCode(status.name())
                .message(message)
                .path(req.getRequestURI())
                .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                .build();
    }
}
