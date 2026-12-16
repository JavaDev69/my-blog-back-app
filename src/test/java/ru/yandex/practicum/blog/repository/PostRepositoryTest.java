package ru.yandex.practicum.blog.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.yandex.practicum.blog.model.Post;
import ru.yandex.practicum.blog.model.PostWithCommentsCount;

import java.util.Optional;

import static java.util.Collections.emptyList;
import static java.util.Collections.emptySet;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Andrew Vilkov
 * @created 15.12.2026 - 18:34
 * @project my-blog-back-app
 */
@DataJdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PostRepositoryTest {
    @Autowired
    private PostRepository postRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setup() {
        jdbcTemplate.execute("ALTER TABLE posts ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.update("INSERT INTO posts (title, text, tags) VALUES (?,?,?)",
                "Заголовок1", "Описание1", new String[]{"tag1", "tag2"});
        jdbcTemplate.update("INSERT INTO posts (title, text, tags) VALUES (?,?,?)",
                "Заголовок2", "Описание2", new String[]{"tag2", "tag3"});
    }

    @Test
    void save_shouldAddPostToDatabase() {
        Post post = Post.builder().title("Заголовок3").text("Описание3").likesCount(0L).tags(emptySet()).build();

        postRepository.save(post);

        Page<PostWithCommentsCount> all =
                postRepository.findWithFilters("", emptyList(), PageRequest.of(0, 5));

        PostWithCommentsCount saved = all.stream()
                .filter(p -> p.id().equals(3L))
                .findFirst()
                .orElse(null);

        assertNotNull(saved);

        assertEquals("Заголовок3", saved.title());
        assertEquals("Описание3", saved.text());
        assertEquals(0, saved.commentsCount());
        assertEquals(0, saved.likesCount());
        assertTrue(saved.tags().isEmpty());
    }

    @Test
    void delete_shouldRemovePostFromDatabase() {
        postRepository.deleteById(2L);

        Page<PostWithCommentsCount> all =
                postRepository.findWithFilters("", emptyList(), PageRequest.of(0, 5));

        Optional<PostWithCommentsCount> removed = all.stream()
                .filter(p -> p.id().equals(2L))
                .findFirst();

        assertNotNull(removed);

        assertTrue(removed.isEmpty());
        assertEquals(1, all.getTotalElements());
    }
}