package ru.yandex.practicum.blog.controller;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.yandex.practicum.blog.dto.PagePostDto;
import ru.yandex.practicum.blog.dto.PostResponseDto;
import ru.yandex.practicum.blog.exception.PostNotFoundException;
import ru.yandex.practicum.blog.handler.BlogExceptionHandler;
import ru.yandex.practicum.blog.service.PostService;

import java.util.List;

import static java.util.Collections.emptyList;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author Andrew Vilkov
 * @created 05.12.2026 - 19:30
 * @project my-blog-back-app
 */
@SpringJUnitConfig(PostController.class)
class PostControllerTest {
    private static final PostResponseDto POST =
            new PostResponseDto(1L, "Title", "Text", List.of("tag1"), 1L, 2L);

    @MockitoBean
    private PostService service;

    @Autowired
    private PostController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        var resolver = new PageableHandlerMethodArgumentResolver();
        resolver.setPageParameterName("pageNumber");
        resolver.setSizeParameterName("pageSize");
        resolver.setOneIndexedParameters(true);
        resolver.setFallbackPageable(PageRequest.of(0, 10));
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(resolver)
                .setControllerAdvice(new BlogExceptionHandler())
                .build();
    }

    @Test
    void testGetEmptyPage() throws Exception {
        when(service.findAll(any(), any())).thenReturn(new PagePostDto(emptyList(), false, false, 0));

        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts").isEmpty())
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.lastPage").value(0L));
    }

    @Test
    void shouldReturnPagedItems() throws Exception {
        Pageable expectedPageable = PageRequest.of(0, 5);
        var page = new PagePostDto(List.of(POST), false, false, 1);

        when(service.findAll(any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/posts")
                        .param("search", "search text")
                        .param("pageNumber", "1")
                        .param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts", Matchers.hasSize(1)))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.lastPage").value(1L));

        verify(service).findAll("search text", expectedPageable);
    }

    @Test
    void testFindById_success() throws Exception {
        when(service.findById(any())).thenReturn(POST);

        mockMvc.perform(get("/api/posts/1"))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.id").value(POST.id()),
                        jsonPath("$.title").value(POST.title()),
                        jsonPath("$.text").value(POST.text()),
                        jsonPath("$.tags", Matchers.equalTo(POST.tags())),
                        jsonPath("$.likesCount").value(POST.likesCount()),
                        jsonPath("$.commentsCount").value(POST.commentsCount())
                );
    }

    @Test
    void testFindByIdMissingPost_failed() throws Exception {
        when(service.findById(any())).thenThrow(new PostNotFoundException(2L));

        mockMvc.perform(get("/api/posts/2"))
                .andExpectAll(
                        status().isNotFound(),
                        jsonPath("$.status", Matchers.equalTo(HttpStatus.NOT_FOUND.value())),
                        jsonPath("$.errorCode", Matchers.equalTo(HttpStatus.NOT_FOUND.name())),
                        jsonPath("$.message").value("Пост с id '2' не найден."),
                        jsonPath("$.path", Matchers.equalTo("/api/posts/2")),
                        jsonPath("$.timestamp", Matchers.notNullValue())
                );
    }

}