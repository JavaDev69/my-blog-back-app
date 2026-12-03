package ru.yandex.practicum.blog.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * @author Andrew Vilkov
 * @created 02.12.2026 - 14:40
 * @project my-blog-back-app
 */
@Data
@Table(name = "comments")
public class Comment {
    @Id
    private Long id;
    private Long postId;
    private String text;
}
