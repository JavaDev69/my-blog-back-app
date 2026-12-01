package ru.yandex.practicum.blog.dto;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 10:53
 * @project my-blog-back-app
 */
public record CommentDto(
        Long id,
        String text,
        Long postId
) {
}
