package ru.yandex.practicum.blog.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * @author Andrew Vilkov
 * @created 02.12.2026 - 15:02
 * @project my-blog-back-app
 */
@Data
@Table(name = "post_images")
public class PostImage {
    @Id
    private Long id;
    private Long postId;
    private String filename;
    private byte[] content;
}
