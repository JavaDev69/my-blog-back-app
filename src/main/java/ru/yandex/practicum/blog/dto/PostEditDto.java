package ru.yandex.practicum.blog.dto;

import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 10:24
 * @project my-blog-back-app
 */
public record PostEditDto(
        @PositiveOrZero Long id,
        String title,
        String text,
        List<String> tags
) {
}
