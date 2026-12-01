package ru.yandex.practicum.blog.dto;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 30.11.2026 - 16:42
 * @project my-blog-back-app
 */
public record PostResponseDto(
        long id,
        String title,
        String text,
        List<String> tags,
        long likesCount,
        long commentsCount
) {
}
