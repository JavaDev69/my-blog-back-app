package ru.yandex.practicum.blog.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.blog.exception.BlogAppException;
import ru.yandex.practicum.blog.exception.PostImageNotFoundException;
import ru.yandex.practicum.blog.model.PostImage;
import ru.yandex.practicum.blog.repository.ImageRepository;
import ru.yandex.practicum.blog.service.ImageService;

import java.io.IOException;

/**
 * @author Andrew Vilkov
 * @created 02.12.2026 - 19:20
 * @project my-blog-back-app
 */
@RequiredArgsConstructor
@Service
public class ImageServiceImpl implements ImageService {
    private final ImageRepository imageRepository;

    @Transactional
    @Override
    public void save(Long id, MultipartFile image) {
        if (image.isEmpty()) {
            throw new BlogAppException("Image is empty");
        }
        PostImage postImage = mapToPostImage(image);
        postImage.setPostId(id);
        imageRepository.deleteByPostId(id);
        imageRepository.save(postImage);
    }

    @Transactional(readOnly = true)
    @Override
    public Resource getImage(Long id) {
        PostImage image = imageRepository.getByPostId(id)
                .orElseThrow(() -> new PostImageNotFoundException(id));
        return new ByteArrayResource(image.getContent());
    }

    private PostImage mapToPostImage(MultipartFile image) {
        try {
            PostImage postImage = new PostImage();
            postImage.setFilename(image.getOriginalFilename());
            postImage.setContent(image.getBytes());
            return postImage;
        } catch (IOException e) {
            throw new BlogAppException("Ошибка маппинга картинки", e);
        }
    }
}
