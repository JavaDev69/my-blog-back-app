package ru.yandex.practicum.blog.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 10:24
 * @project my-blog-back-app
 */
public record PostCreateDto(
        @NotBlank String title,
        @NotBlank String text,
        List<String> tags
) {
}
