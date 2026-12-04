package ru.yandex.practicum.blog.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 10:24
 * @project my-blog-back-app
 */
public record PostCreateDto(
        @NotBlank @Length(max = 50, min = 1) String title,
        @NotBlank String text,
        List<@Length(min = 1, max = 32) String> tags
) {
}
