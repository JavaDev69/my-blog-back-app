package ru.yandex.practicum.blog.service;

import org.springframework.data.domain.Pageable;
import ru.yandex.practicum.blog.dto.PagePostDto;
import ru.yandex.practicum.blog.dto.PostCreateDto;
import ru.yandex.practicum.blog.dto.PostEditDto;
import ru.yandex.practicum.blog.dto.PostResponseDto;

/**
 * @author Andrew Vilkov
 * @created 01.12.2026 - 16:21
 * @project my-blog-back-app
 */
public interface PostService {
    PagePostDto findAll(String search, Pageable pageable);

    PostResponseDto create(PostCreateDto createDto);

    void delete(Long id);

    Long addLikeToPostById(Long id);

    PostResponseDto findById(Long id);

    boolean existById(Long id);

    PostResponseDto edit(Long id, PostEditDto editDto);
}
