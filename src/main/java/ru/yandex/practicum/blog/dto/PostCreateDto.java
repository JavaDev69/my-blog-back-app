package ru.yandex.practicum.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 10:24
 * @project my-blog-back-app
 */
public record PostCreateDto(
        @NotBlank @Size(max = 50) String title,
        @NotBlank String text,
        List<@Size(min = 1, max = 32) String> tags
) {
}
