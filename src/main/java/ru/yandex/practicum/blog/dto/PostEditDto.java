package ru.yandex.practicum.blog.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 10:24
 * @project my-blog-back-app
 */
public record PostEditDto(
        @PositiveOrZero Long id,

        @Size(max = 50)
        @Pattern(regexp = PostEditDto.HAS_TEXT,
                message = "Укажите хотя бы один непробельный символ")
        String title,

        @Pattern(regexp = PostEditDto.HAS_TEXT,
                message = "Укажите хотя бы один непробельный символ")
        String text,

        List<@Size(min = 1, max = 32) String> tags
) {
    static final String HAS_TEXT = "(?sU)\\s*+\\S.*";
}
