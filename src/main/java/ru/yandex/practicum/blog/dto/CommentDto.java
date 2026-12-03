package ru.yandex.practicum.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 10:53
 * @project my-blog-back-app
 */
public record CommentDto(
        @NotNull @PositiveOrZero Long id,
        @NotBlank String text,
        @NotNull @PositiveOrZero Long postId
) {
}
