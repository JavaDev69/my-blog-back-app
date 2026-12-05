package ru.yandex.practicum.blog.service.testdata;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import ru.yandex.practicum.blog.model.Post;
import ru.yandex.practicum.blog.model.PostWithCommentsCount;

import java.util.List;

/**
 * @author Andrew Vilkov
 * @created 05.12.2026 - 16:00
 * @project my-blog-back-app
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PostTestDataProvider {
    private static final Post.PostBuilder validBuilder = Post.builder()
            .id(1L)
            .title("Первый пост")
            .text("Текст первого поста.")
            .likesCount(5L)
            .tags(List.of("java", "spring"));

    public static Post createValidPost() {
        return validBuilder.build();
    }

    public static PostWithCommentsCount createValidPostWithCommentsCount() {
        Post post = validBuilder.build();

        return new PostWithCommentsCount(
                post.getId(),
                post.getTitle(),
                post.getText(),
                post.getLikesCount(),
                1L,
                post.getTags()
        );
    }
}
