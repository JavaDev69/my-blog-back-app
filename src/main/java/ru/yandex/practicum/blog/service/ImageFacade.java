package ru.yandex.practicum.blog.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author Andrew Vilkov
 * @created 04.12.2026 - 12:37
 * @project my-blog-back-app
 */
public interface ImageFacade {

    void save(Long postId, MultipartFile image);

    Resource getImageByPostId(Long postId);
}
