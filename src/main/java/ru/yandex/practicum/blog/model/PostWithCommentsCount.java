package ru.yandex.practicum.blog.model;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 04.12.2026 - 16:15
 * @project my-blog-back-app
 */
public record PostWithCommentsCount(
        Long id,
        String title,
        String text,
        Long likesCount,
        Long commentsCount,
        List<String> tags
) {

}
