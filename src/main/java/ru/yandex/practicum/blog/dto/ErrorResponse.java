package ru.yandex.practicum.blog.dto;

import lombok.Builder;

import java.time.LocalDateTime;

/**
 * @author Andrew Vilkov
 * @created 03.12.2026 - 13:07
 * @project my-blog-back-app
 */
@Builder
public record ErrorResponse(
        int status,
        String errorCode,
        String message,
        String path,
        LocalDateTime timestamp
) {
}
