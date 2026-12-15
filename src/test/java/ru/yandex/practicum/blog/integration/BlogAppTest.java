package ru.yandex.practicum.blog.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.blog.model.Post;
import ru.yandex.practicum.blog.repository.PostRepository;

import java.util.Set;

import static org.hamcrest.Matchers.contains;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author Andrew Vilkov
 * @created 05.12.2026 - 17:29
 * @project my-blog-back-app
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class BlogAppTest {
    @Autowired
    private PostRepository posts;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsReadsAndDeletesPost() throws Exception {
        var response = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"First post","text":"Post body","tags":["java","mvc"]}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse();
        long id = JsonPath.parse(response.getContentAsString()).read("$.id", Long.class);

        Post saved = posts.findById(id).orElseThrow();
        assertEquals("First post", saved.getTitle());
        assertEquals("Post body", saved.getText());
        assertEquals(Set.of("java", "mvc"), saved.getTags());

        mockMvc.perform(post("/api/posts/{id}/likes", id))
                .andExpect(status().isCreated())
                .andExpect(content().string("1"));

        mockMvc.perform(get("/api/posts/{id}", id))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.id").value(id),
                        jsonPath("$.likesCount").value(1),
                        jsonPath("$.commentsCount").value(0)
                );

        mockMvc.perform(delete("/api/posts/{id}", id))
                .andExpectAll(status().isNoContent(), content().string(""));

        assertFalse(posts.existsById(id));
        mockMvc.perform(get("/api/posts/{id}", id))
                .andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @CsvSource({
            "sPrInG,       1, Spring JDBC,  2",
            "#java #mvc,   1, Spring MVC,   1",
            "Spring #mvc,  1, Spring MVC,   1",
            "#java,        2, Spring MVC,   2"
    })
    void filtersAndPaginatesPosts(String search, int page, String title, int lastPage) throws Exception {
        savePost("Spring MVC", "java", "mvc");
        savePost("Spring JDBC", "java", "jdbc");
        savePost("Web MVC", "mvc");

        mockMvc.perform(get("/api/posts")
                        .param("search", search)
                        .param("pageNumber", String.valueOf(page))
                        .param("pageSize", "1"))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.posts[*].title", contains(title)),
                        jsonPath("$.lastPage").value(lastPage),
                        jsonPath("$.hasPrev").value(page > 1),
                        jsonPath("$.hasNext").value(page < lastPage)
                );
    }

    private void savePost(String title, String... tags) {
        posts.save(Post.builder().title(title).text("Post body").likesCount(0L).tags(Set.of(tags)).build());
    }
}
