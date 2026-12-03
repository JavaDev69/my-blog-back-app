package ru.yandex.practicum.blog.handler;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import ru.yandex.practicum.blog.dto.ErrorResponse;
import ru.yandex.practicum.blog.exception.CommentNotFoundException;
import ru.yandex.practicum.blog.exception.PostImageNotFoundException;
import ru.yandex.practicum.blog.exception.PostNotFoundException;

import java.time.LocalDateTime;

/**
 * @author Andrew Vilkov
 * @created 03.12.2026 - 12:54
 * @project my-blog-back-app
 */
@RestControllerAdvice
public class BlogExceptionHandler {

    @ExceptionHandler({
            PostNotFoundException.class,
            PostImageNotFoundException.class,
            CommentNotFoundException.class
    })
    public ResponseEntity<ErrorResponse> notFoundErrorHandler(HttpServletRequest req, Exception e) {
        ErrorResponse body = getErrorResponse(HttpStatus.NOT_FOUND, req, e);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorResponse> badRequestErrorHandler(HttpServletRequest req, Exception e) {
        ErrorResponse body = getErrorResponse(HttpStatus.BAD_REQUEST, req, e);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> defaultErrorHandler(HttpServletRequest req, Exception e) {
        ErrorResponse body = getErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, req, e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    private ErrorResponse getErrorResponse(HttpStatus status, HttpServletRequest req, Exception e) {

        return ErrorResponse.builder()
                .status(status.value())
                .errorCode(status.name())
                .message(e.getLocalizedMessage())
                .path(req.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();
    }
}
