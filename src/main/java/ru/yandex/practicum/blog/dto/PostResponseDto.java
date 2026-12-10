package ru.yandex.practicum.blog.dto;

import java.util.Set;

/**
 * @author Andrew Vilkov
 * @created 30.11.2026 - 16:42
 * @project my-blog-back-app
 */
public record PostResponseDto(
        Long id,
        String title,
        String text,
        Set<String> tags,
        long likesCount,
        long commentsCount
) {
}
