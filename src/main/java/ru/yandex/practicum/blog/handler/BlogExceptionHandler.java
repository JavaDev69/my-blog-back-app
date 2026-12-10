package ru.yandex.practicum.blog.handler;

import jakarta.servlet.http.HttpServletRequest;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import ru.yandex.practicum.blog.dto.ErrorResponse;
import ru.yandex.practicum.blog.exception.CommentNotFoundException;
import ru.yandex.practicum.blog.exception.ForbiddenOperationException;
import ru.yandex.practicum.blog.exception.PostImageNotFoundException;
import ru.yandex.practicum.blog.exception.PostNotFoundException;
import ru.yandex.practicum.blog.exception.PostUpdateException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.stream.Collectors;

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
public class BlogExceptionHandler extends ResponseEntityExceptionHandler {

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
            PostUpdateException.class,
            IllegalArgumentException.class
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
    public ErrorResponse defaultErrorHandler(HttpServletRequest req) {
        return getErrorResponse(INTERNAL_SERVER_ERROR, req, INTERNAL_SERVER_ERROR.getReasonPhrase());
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleExceptionInternal(
            Exception ex, @Nullable Object body, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {

        HttpServletRequest servletRequest = ((ServletWebRequest) request).getRequest();
        HttpStatus httpStatus = HttpStatus.resolve(statusCode.value());

        String code = httpStatus == null ? "HTTP_" + statusCode.value() : httpStatus.name();
        String message = switch (ex) {
            case MethodArgumentNotValidException invalid -> invalid.getBindingResult().getFieldErrors().stream()
                    .map(error -> error.getField() + " - " + error.getDefaultMessage())
                    .distinct()
                    .sorted()
                    .collect(Collectors.joining(", "));
            case HttpMessageNotReadableException ignored -> "Тело запроса отсутствует или некорректно";
            default -> httpStatus == null ? code : httpStatus.getReasonPhrase();
        };

        if (message.isEmpty()) {
            message = "Ошибка проверки запроса";
        }

        ErrorResponse response = new ErrorResponse(
                statusCode.value(), code, message,
                servletRequest.getRequestURI(), LocalDateTime.now(ZoneId.systemDefault())
        );

        return super.handleExceptionInternal(ex, response, headers, statusCode, request);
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
