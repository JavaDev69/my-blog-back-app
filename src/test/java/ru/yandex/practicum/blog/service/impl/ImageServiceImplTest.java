package ru.yandex.practicum.blog.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.blog.exception.BlogAppException;
import ru.yandex.practicum.blog.exception.PostImageNotFoundException;
import ru.yandex.practicum.blog.exception.PostNotFoundException;
import ru.yandex.practicum.blog.model.PostImage;
import ru.yandex.practicum.blog.repository.ImageRepository;
import ru.yandex.practicum.blog.repository.PostRepository;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * @author Andrew Vilkov
 * @created 05.12.2026 - 19:46
 * @project my-blog-back-app
 */
@SpringJUnitConfig(ImageServiceImpl.class)
class ImageServiceImplTest {

    private static final long POST_ID = 17L;

    @Autowired
    private ImageServiceImpl imageService;

    @MockitoBean
    private ImageRepository imageRepository;

    @MockitoBean
    private PostRepository postRepository;

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = 42L)
    void save_createsOrReplacesImage(Long existingImageId) {
        byte[] content = {1, 2, 3};
        var file = new MockMultipartFile("image", "new.png", "image/png", content);
        var existing = Optional.ofNullable(existingImageId).map(id -> {
            var image = new PostImage();
            image.setId(id);
            image.setPostId(POST_ID);
            image.setFilename("old.png");
            image.setContent(new byte[]{4});
            return image;
        });
        when(postRepository.lockIdForImageUpdate(POST_ID)).thenReturn(Optional.of(POST_ID));
        when(imageRepository.getByPostId(POST_ID)).thenReturn(existing);

        imageService.save(POST_ID, file);

        var order = inOrder(postRepository, imageRepository);
        var captor = ArgumentCaptor.forClass(PostImage.class);
        order.verify(postRepository).lockIdForImageUpdate(POST_ID);
        order.verify(imageRepository).getByPostId(POST_ID);
        order.verify(imageRepository).save(captor.capture());
        var saved = captor.getValue();
        assertEquals(existingImageId, saved.getId());
        assertEquals(POST_ID, saved.getPostId());
        assertEquals("new.png", saved.getFilename());
        assertArrayEquals(content, saved.getContent());
    }

    @Test
    void save_whenFileEmpty_rejectsBeforeAccessingRepositories() {
        var file = new MockMultipartFile("image", new byte[0]);

        var exception = assertThrows(IllegalArgumentException.class, () -> imageService.save(POST_ID, file));

        assertEquals("Image is empty", exception.getMessage());
        verifyNoInteractions(postRepository, imageRepository);
    }

    @Test
    void save_whenPostMissing_throwsWithoutAccessingImages() {
        var file = new MockMultipartFile("image", new byte[]{1});
        when(postRepository.lockIdForImageUpdate(POST_ID)).thenReturn(Optional.empty());

        assertThrows(PostNotFoundException.class, () -> imageService.save(POST_ID, file));

        verify(postRepository).lockIdForImageUpdate(POST_ID);
        verifyNoInteractions(imageRepository);
    }

    @Test
    void save_whenFileReadFails_preservesCauseAndSkipsSave() throws IOException {
        var file = mock(MultipartFile.class);
        var cause = new IOException("Cannot read image");
        when(file.isEmpty()).thenReturn(false);
        when(file.getBytes()).thenThrow(cause);
        when(postRepository.lockIdForImageUpdate(POST_ID)).thenReturn(Optional.of(POST_ID));

        var exception = assertThrows(BlogAppException.class, () -> imageService.save(POST_ID, file));

        assertSame(cause, exception.getCause());
        verify(imageRepository, never()).save(any());
    }

    @Test
    void getImageByPostId_returnsStoredContent() throws IOException {
        byte[] content = {0, -1, 42};
        var image = new PostImage();
        image.setContent(content);
        when(imageRepository.getByPostId(POST_ID)).thenReturn(Optional.of(image));

        var resource = imageService.getImageByPostId(POST_ID);

        assertArrayEquals(content, resource.getContentAsByteArray());
    }

    @Test
    void getImageByPostId_whenImageMissing_throws() {
        when(imageRepository.getByPostId(POST_ID)).thenReturn(Optional.empty());

        var exception = assertThrows(PostImageNotFoundException.class, () -> imageService.getImageByPostId(POST_ID));

        assertEquals("Картинка для поста с id '%d' не найдена.".formatted(POST_ID), exception.getMessage());
    }
}
