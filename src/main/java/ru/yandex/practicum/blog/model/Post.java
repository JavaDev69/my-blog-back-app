package ru.yandex.practicum.blog.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 10:11
 * @project my-blog-back-app
 */
@Builder(toBuilder = true)
@FieldNameConstants
@NoArgsConstructor
@AllArgsConstructor
@Data
@Table(name = "posts")
public class Post {
    @Id
    private Long id;
    private String title;
    private String text;
    private Long likesCount;
    private List<String> tags;
}
