package ru.yandex.practicum.blog.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.yandex.practicum.blog.exception.PostImageNotFoundException;
import ru.yandex.practicum.blog.handler.BlogExceptionHandler;
import ru.yandex.practicum.blog.service.ImageService;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author Andrew Vilkov
 * @created 05.12.2026 - 21:05
 * @project my-blog-back-app
 */
@SpringJUnitConfig(PostImageController.class)
class PostImageControllerTest {
    private static final String IMAGE_PATH = "/api/posts/1/image";

    @MockitoBean
    private ImageService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp(@Autowired PostImageController controller) {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new BlogExceptionHandler())
                .build();
    }

    @Test
    void testGetImageByPostId_success() throws Exception {
        byte[] image = {0, 1, -1};
        when(service.getImageByPostId(1L)).thenReturn(new ByteArrayResource(image));

        mockMvc.perform(get(IMAGE_PATH))
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_OCTET_STREAM),
                        content().bytes(image)
                );
    }

    @Test
    void testGetMissingImage_failed() throws Exception {
        when(service.getImageByPostId(1L)).thenThrow(new PostImageNotFoundException(1L));

        mockMvc.perform(get(IMAGE_PATH))
                .andExpectAll(status().isNotFound(), jsonPath("$.errorCode").value("NOT_FOUND"));
    }

    @Test
    void testChangeImageByPostId_success() throws Exception {
        var image = new MockMultipartFile("image", "post.png", MediaType.IMAGE_PNG_VALUE, new byte[]{1, 2});

        mockMvc.perform(multipart(HttpMethod.PUT, IMAGE_PATH).file(image))
                .andExpectAll(status().isOk(), content().string(""));

        verify(service).save(1L, image);
    }

    @Test
    void testChangeImageWithoutFile_failed() throws Exception {
        mockMvc.perform(multipart(HttpMethod.PUT, IMAGE_PATH))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
