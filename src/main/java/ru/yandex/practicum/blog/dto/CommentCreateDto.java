package ru.yandex.practicum.blog.dto;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 10:57
 * @project my-blog-back-app
 */
public record CommentCreateDto(
        String text,
        Long postId
) {
}
