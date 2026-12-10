package ru.yandex.practicum.blog.dto;

import lombok.Builder;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 11:25
 * @project my-blog-back-app
 */
@Builder
public record PagePostDto(
        List<PostResponseDto> posts,
        boolean hasPrev,
        boolean hasNext,
        long lastPage
) {
}
