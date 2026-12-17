package ru.yandex.practicum.blog.controller;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.blog.dto.CommentCreateDto;
import ru.yandex.practicum.blog.dto.CommentDto;
import ru.yandex.practicum.blog.exception.CommentNotFoundException;
import ru.yandex.practicum.blog.repository.PostRepository;
import ru.yandex.practicum.blog.service.CommentService;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author Andrew Vilkov
 * @created 05.12.2026 - 20:47
 * @project my-blog-back-app
 */
@WebMvcTest(PostCommentController.class)
class PostCommentControllerTest {
    private static final String COMMENTS_PATH = "/api/posts/1/comments";
    private static final String COMMENT_PATH = COMMENTS_PATH + "/2";
    private static final CommentDto COMMENT = new CommentDto(2L, "Comment", 1L);

    @MockitoBean
    private CommentService service;
    @MockitoBean
    private PostRepository postRepository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetComments_success() throws Exception {
        when(service.findAllByPostId(1L)).thenReturn(List.of(COMMENT));

        mockMvc.perform(get(COMMENTS_PATH))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$", Matchers.hasSize(1)),
                        jsonPath("$[0].id").value(COMMENT.id())
                );
    }

    @Test
    void testGetCommentById_success() throws Exception {
        when(service.findById(1L, 2L)).thenReturn(COMMENT);

        mockMvc.perform(get(COMMENT_PATH))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.id").value(COMMENT.id()),
                        jsonPath("$.text").value(COMMENT.text()),
                        jsonPath("$.postId").value(COMMENT.postId())
                );
    }

    @Test
    void testGetMissingComment_failed() throws Exception {
        when(service.findById(1L, 2L)).thenThrow(new CommentNotFoundException(1L, 2L));

        mockMvc.perform(get(COMMENT_PATH))
                .andExpectAll(status().isNotFound(), jsonPath("$.errorCode").value("NOT_FOUND"));
    }

    @Test
    void testAddCommentToPost_success() throws Exception {
        when(service.addComment(1L, new CommentCreateDto("Comment", 1L))).thenReturn(COMMENT);

        mockMvc.perform(post(COMMENTS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"Comment","postId":1}
                                """))
                .andExpectAll(status().isCreated(), jsonPath("$.id").value(COMMENT.id()));
    }

    @Test
    void testEditComment_success() throws Exception {
        when(service.editComment(1L, 2L, COMMENT)).thenReturn(COMMENT);

        mockMvc.perform(put(COMMENT_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":2,"text":"Comment","postId":1}
                                """))
                .andExpectAll(status().isOk(), jsonPath("$.text").value(COMMENT.text()));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            POST | /api/posts/1/comments   | {"text":"Comment","postId":3}
            PUT  | /api/posts/1/comments/2 | {"id":2,"text":"Comment","postId":3}
            PUT  | /api/posts/1/comments/2 | {"id":3,"text":"Comment","postId":1}
            """)
    void testMismatchedId_failed(String method, String path, String body) throws Exception {
        mockMvc.perform(request(HttpMethod.valueOf(method), path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpectAll(status().isForbidden(), jsonPath("$.errorCode").value("FORBIDDEN"));

        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            POST | /api/posts/1/comments   | {"text":" ","postId":1}
            PUT  | /api/posts/1/comments/2 | {"id":2,"text":" ","postId":1}
            """)
    void testBlankText_failed(String method, String path, String body) throws Exception {
        mockMvc.perform(request(HttpMethod.valueOf(method), path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpectAll(status().isBadRequest(), jsonPath("$.message", Matchers.containsString("text")));

        verifyNoInteractions(service);
    }

    @Test
    void testDeleteComment_success() throws Exception {
        mockMvc.perform(delete(COMMENT_PATH))
                .andExpectAll(status().isNoContent(), content().string(""));

        verify(service).deleteComment(1L, 2L);
    }
}
