package ru.yandex.practicum.blog.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.blog.dto.PostResponseDto;
import ru.yandex.practicum.blog.service.ImageFacade;
import ru.yandex.practicum.blog.service.ImageService;
import ru.yandex.practicum.blog.service.PostService;

/**
 * @author Andrew Vilkov
 * @created 04.12.2026 - 12:39
 * @project my-blog-back-app
 */
@Service
@RequiredArgsConstructor
public class ImageFacadeImpl implements ImageFacade {
    private final ImageService imageService;
    private final PostService postService;

    @Override
    public void save(Long postId, MultipartFile image) {
        PostResponseDto post = postService.findById(postId);
        imageService.save(post.id(), image);
    }

    @Override
    public Resource getImageByPostId(Long postId) {
        return imageService.getImage(postId);
    }
}
