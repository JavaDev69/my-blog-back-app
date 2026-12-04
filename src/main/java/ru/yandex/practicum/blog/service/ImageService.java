package ru.yandex.practicum.blog.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author Andrew Vilkov
 * @created 02.12.2026 - 19:20
 * @project my-blog-back-app
 */
public interface ImageService {
    void save(Long id, MultipartFile image);

    Resource getImageByPostId(Long id);

}
