package ru.yandex.practicum.blog.model;

import lombok.Data;
import lombok.experimental.FieldNameConstants;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

import java.util.List;
import java.util.Set;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 10:11
 * @project my-blog-back-app
 */
@FieldNameConstants
@Data
@Table(name = "posts")
public class Post {
    @Id
    private Long id;
    private String title;
    private String text;
    private Long likesCount;
    private List<String> tags;
    @MappedCollection(idColumn = "post_id")
    private Set<Comment> comments;
}
